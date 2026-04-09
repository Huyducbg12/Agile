export interface ScannerController {
  start: () => Promise<void>
  stop: () => Promise<void>
}

export interface BarcodeDetectorScannerOptions {
  videoElement: HTMLVideoElement
  onDetected: (value: string) => void
  onCameraReady?: () => void
  preferredCameraId?: string | null
}

export function isBarcodeDetectorSupported(): boolean {
  return typeof window !== 'undefined' && 'BarcodeDetector' in window && !!navigator.mediaDevices?.getUserMedia
}

export function createBarcodeDetectorScanner(options: BarcodeDetectorScannerOptions): ScannerController {
  let stream: MediaStream | null = null
  let frameId = 0
  let stopped = true
  let detecting = false
  let starting = false

  const BarcodeDetectorCtor = (window as any).BarcodeDetector
  const detector = new BarcodeDetectorCtor({ formats: ['qr_code'] })

  const scanFrame = async () => {
    if (stopped) {
      return
    }

    frameId = window.requestAnimationFrame(scanFrame)

    if (detecting || options.videoElement.readyState < HTMLMediaElement.HAVE_CURRENT_DATA) {
      return
    }

    detecting = true
    try {
      const barcodes = await detector.detect(options.videoElement)
      const firstBarcode = Array.isArray(barcodes) ? barcodes.find((barcode: any) => normalizeRawValue(barcode?.rawValue)) : null
      if (firstBarcode?.rawValue) {
        options.onDetected(String(firstBarcode.rawValue))
      }
    }
    finally {
      detecting = false
    }
  }

  return {
    async start() {
      if (starting || (!stopped && stream)) {
        return
      }

      ensureCameraApiAvailable()
      starting = true
      stopped = false
      try {
        stream = await tryGetCameraStream(options.preferredCameraId)

        options.videoElement.srcObject = stream
        options.videoElement.setAttribute('playsinline', 'true')
        options.videoElement.muted = true
        await options.videoElement.play()
        options.onCameraReady?.()
        scanFrame()
      }
      catch (error) {
        await this.stop()
        throw error
      }
      finally {
        starting = false
      }
    },
    async stop() {
      stopped = true
      starting = false
      if (frameId) {
        window.cancelAnimationFrame(frameId)
        frameId = 0
      }

      if (options.videoElement.srcObject) {
        const mediaStream = options.videoElement.srcObject as MediaStream
        stopStream(mediaStream)
        options.videoElement.srcObject = null
      }

      if (stream) {
        stopStream(stream)
        stream = null
      }
    },
  }
}

function normalizeRawValue(value: unknown): string {
  return typeof value === 'string' ? value.trim() : ''
}

async function tryGetCameraStream(preferredCameraId?: string | null) {
  const fallbackConstraints = await buildCameraConstraints(preferredCameraId)

  let lastError: unknown = null

  for (const video of fallbackConstraints) {
    try {
      return await navigator.mediaDevices.getUserMedia({
        audio: false,
        video,
      })
    }
    catch (error) {
      lastError = error
    }
  }

  throw lastError || new Error('Không thể khởi động camera.')
}

function ensureCameraApiAvailable() {
  if (!navigator.mediaDevices?.getUserMedia) {
    throw new Error('Trình duyệt không hỗ trợ truy cập camera.')
  }
}

async function buildCameraConstraints(preferredCameraId?: string | null): Promise<Array<MediaTrackConstraints | boolean>> {
  const constraints: Array<MediaTrackConstraints | boolean> = [
    {
      facingMode: { exact: 'environment' },
      width: { ideal: 1280 },
      height: { ideal: 720 },
    },
    {
      facingMode: { ideal: 'environment' },
      width: { ideal: 1280 },
      height: { ideal: 720 },
    },
    {
      facingMode: { ideal: 'user' },
      width: { ideal: 1280 },
      height: { ideal: 720 },
    },
    {
      width: { ideal: 1280 },
      height: { ideal: 720 },
    },
    true,
  ]

  const cameras = await resolvePreferredCameraDevices(preferredCameraId)
  const deviceConstraints = cameras.map(camera => ({
    deviceId: { exact: camera.deviceId },
    width: { ideal: 1280 },
    height: { ideal: 720 },
  }))

  return [...deviceConstraints, ...constraints]
}

async function resolvePreferredCameraDevices(preferredCameraId?: string | null) {
  ensureCameraApiAvailable()
  let devices = await navigator.mediaDevices.enumerateDevices().catch(() => [])
  let cameras = devices.filter(device => device.kind === 'videoinput')

  if (cameras.length === 0) {
    const tempStream = await navigator.mediaDevices.getUserMedia({
      audio: false,
      video: true,
    }).catch(() => null)

    tempStream?.getTracks().forEach(track => track.stop())
    devices = await navigator.mediaDevices.enumerateDevices().catch(() => [])
    cameras = devices.filter(device => device.kind === 'videoinput')
  }

  return cameras.sort((left, right) => scoreCamera(right.label, right.deviceId === preferredCameraId) - scoreCamera(left.label, left.deviceId === preferredCameraId))
}

function scoreCamera(label?: string, preferred = false) {
  if (preferred) {
    return 5
  }
  if (!label) {
    return 0
  }
  if (/back|rear|environment|sau/i.test(label)) {
    return 3
  }
  if (/front|user|trước/i.test(label)) {
    return 1
  }
  return 2
}

function stopStream(mediaStream: MediaStream) {
  mediaStream.getTracks().forEach((track) => {
    try {
      track.stop()
    }
    catch {
      // Ignore individual track stop failures so scanner teardown never crashes.
    }
  })
}
