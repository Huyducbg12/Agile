import type { Ref } from 'vue'
import { computed, onBeforeUnmount, ref } from 'vue'
import { createBarcodeDetectorScanner, isBarcodeDetectorSupported, type ScannerController } from '@/utils/scanner/barcodeDetectorScanner'
import { createHtml5QrcodeScanner } from '@/utils/scanner/html5QrcodeScanner'

type ScannerEngine = 'native' | 'fallback' | null
type ScannerStatus = 'idle' | 'requesting-permission' | 'camera-ready' | 'scanning' | 'success' | 'error' | 'unsupported'

export interface UseQrScannerOptions {
  videoRef: Ref<HTMLVideoElement | null>
  fallbackElementId: string
  preferredCameraId?: Ref<string | null>
  cooldownMs?: number
  onDetected: (value: string) => void
}

export function useQrScanner(options: UseQrScannerOptions) {
  const status = ref<ScannerStatus>('idle')
  const engine = ref<ScannerEngine>(null)
  const errorMessage = ref('')
  const hintMessage = ref('')
  const isCoolingDown = ref(false)

  let controller: ScannerController | null = null
  let cooldownTimer: ReturnType<typeof window.setTimeout> | null = null
  let lastDetectedValue = ''
  let lastDetectedAt = 0
  let mounted = true
  let scannerSession = 0
  let startingPromise: Promise<void> | null = null

  const usingFallback = computed(() => engine.value === 'fallback')

  function normalizeScannerError(error: unknown): string {
    const message = error instanceof Error ? error.message : String(error || '')

    if (!window.isSecureContext && !/localhost|127\.0\.0\.1/.test(window.location.hostname)) {
      return 'Camera chỉ hoạt động trên localhost, 127.0.0.1 hoặc https bảo mật.'
    }
    if (/NotAllowedError|Permission/i.test(message)) {
      return 'Bạn chưa cấp quyền camera cho trình duyệt.'
    }
    if (/NotFoundError|DevicesNotFoundError|camera/i.test(message)) {
      return 'Không tìm thấy camera phù hợp trên thiết bị.'
    }
    if (/OverconstrainedError/i.test(message)) {
      return 'Thiết bị không có camera phù hợp với cấu hình quét hiện tại.'
    }
    if (/NotReadableError|TrackStartError|Could not start video source/i.test(message)) {
      return 'Camera đang được ứng dụng khác sử dụng.'
    }
    if (/AbortError/i.test(message)) {
      return 'Camera đã bị ngắt trong lúc khởi động. Hãy thử bật lại camera.'
    }
    if (/secure|context|Only secure origins/i.test(message)) {
      return 'Camera chỉ hoạt động trên localhost, 127.0.0.1 hoặc https bảo mật.'
    }

    return 'Không thể khởi động camera quét CCCD.'
  }

  function enterCooldown(value: string) {
    const now = Date.now()
    const cooldownMs = options.cooldownMs ?? 1800

    if (value === lastDetectedValue && now - lastDetectedAt < cooldownMs) {
      return true
    }

    lastDetectedValue = value
    lastDetectedAt = now
    isCoolingDown.value = true

    if (cooldownTimer) {
      window.clearTimeout(cooldownTimer)
    }

    cooldownTimer = window.setTimeout(() => {
      isCoolingDown.value = false
    }, cooldownMs)

    return false
  }

  function resetDetectionWindow() {
    lastDetectedAt = 0
    lastDetectedValue = ''
  }

  async function stop(preserveStatus = false, invalidateSession = true) {
    if (invalidateSession) {
      scannerSession += 1
    }

    if (cooldownTimer) {
      window.clearTimeout(cooldownTimer)
      cooldownTimer = null
    }

    const currentController = controller
    controller = null

    if (currentController) {
      try {
        await currentController.stop()
      }
      catch {
        // Ignore scanner shutdown noise to avoid breaking modal close/unmount flows.
      }
    }

    engine.value = null

    if (!preserveStatus && status.value !== 'success') {
      status.value = 'idle'
    }
  }

  async function start() {
    if (!mounted) {
      return
    }

    if (startingPromise) {
      return startingPromise
    }

    await stop(false, false)

    const currentSession = scannerSession + 1
    scannerSession = currentSession
    resetDetectionWindow()
    errorMessage.value = ''
    hintMessage.value = ''
    status.value = 'requesting-permission'

    const handleDetected = async (value: string) => {
      if (!mounted || currentSession !== scannerSession) {
        return
      }
      if (!value || enterCooldown(value)) {
        return
      }

      status.value = 'success'
      hintMessage.value = 'Đã quét thành công, đang xử lý dữ liệu CCCD.'
      await stop(true)
      await Promise.resolve(options.onDetected(value))
    }

    startingPromise = (async () => {
      try {
        if (!mounted || currentSession !== scannerSession) {
          return
        }

        if (options.videoRef.value && isBarcodeDetectorSupported()) {
          try {
            engine.value = 'native'
            controller = createBarcodeDetectorScanner({
              videoElement: options.videoRef.value,
              preferredCameraId: options.preferredCameraId?.value ?? null,
              onDetected: (value) => {
                void handleDetected(value)
              },
              onCameraReady: () => {
                if (!mounted || currentSession !== scannerSession) {
                  return
                }
                status.value = 'camera-ready'
                hintMessage.value = 'Đưa mã QR CCCD vào giữa khung để quét tự động.'
              },
            })

            await controller.start()
            if (!mounted || currentSession !== scannerSession) {
              await stop(false, false)
              return
            }
            status.value = 'scanning'
            return
          }
          catch {
            await stop(false, false)
          }
        }

        if (!mounted || currentSession !== scannerSession) {
          return
        }

        await startFallbackScanner(currentSession, handleDetected)
      }
      catch (error) {
        if (!mounted || currentSession !== scannerSession) {
          return
        }
        errorMessage.value = normalizeScannerError(error)
        status.value = engine.value ? 'error' : 'unsupported'
      }
      finally {
        startingPromise = null
      }
    })()

    return startingPromise
  }

  async function startFallbackScanner(session: number, handleDetected: (value: string) => Promise<void>) {
    if (!options.fallbackElementId) {
      throw new Error('Fallback scanner chưa được cấu hình.')
    }

    engine.value = 'fallback'
    hintMessage.value = 'Đang mở camera bằng chế độ tương thích để quét CCCD.'
    controller = createHtml5QrcodeScanner({
      elementId: options.fallbackElementId,
      preferredCameraId: options.preferredCameraId?.value ?? null,
      onDetected: (value) => {
        void handleDetected(value)
      },
      onCameraReady: () => {
        if (!mounted || session !== scannerSession) {
          return
        }
        status.value = 'camera-ready'
        hintMessage.value = 'Đưa mã QR CCCD vào giữa khung để nhận dữ liệu tự động.'
      },
    })
    await controller.start()
    if (!mounted || session !== scannerSession) {
      await stop(false, false)
      return
    }
    status.value = 'scanning'
  }

  async function retry() {
    resetDetectionWindow()
    status.value = 'idle'
    await start()
  }

  onBeforeUnmount(() => {
    mounted = false
    void stop(false, false)
  })

  return {
    start,
    stop,
    retry,
    status,
    engine,
    usingFallback,
    errorMessage,
    hintMessage,
    isCoolingDown,
  }
}
