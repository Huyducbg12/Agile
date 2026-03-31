import type { ScannerController } from './barcodeDetectorScanner'

export interface Html5QrcodeScannerOptions {
  elementId: string
  onDetected: (value: string) => void
  onCameraReady?: () => void
  preferredCameraId?: string | null
}

export function createHtml5QrcodeScanner(options: Html5QrcodeScannerOptions): ScannerController {
  let scanner: any = null
  let started = false
  let starting = false

  async function resolveScannerModule() {
    return import('html5-qrcode')
  }

  return {
    async start() {
      if (starting || started) {
        return
      }

      ensureCameraSupport()
      starting = true
      const { Html5Qrcode, Html5QrcodeSupportedFormats } = await resolveScannerModule()
      const container = document.getElementById(options.elementId)
      if (container) {
        container.innerHTML = ''
      }

      scanner = new Html5Qrcode(options.elementId, {
        formatsToSupport: [Html5QrcodeSupportedFormats.QR_CODE],
        verbose: false,
      })

      const config = {
        fps: 20,
        qrbox: (width: number, height: number) => {
          const edge = Math.floor(Math.min(width, height) * 0.7)
          return { width: edge, height: edge }
        },
        aspectRatio: 1.777,
        disableFlip: true,
        experimentalFeatures: {
          useBarCodeDetectorIfSupported: true,
        },
      }

      const onDetected = (decodedText: string) => {
        if (decodedText?.trim()) {
          options.onDetected(decodedText.trim())
        }
      }

      const startCandidates = [
        { facingMode: { exact: 'environment' } },
        { facingMode: { ideal: 'environment' } },
      ]

      const cameras = await resolveCameraList(Html5Qrcode)
      const preferredCameraIds = resolvePreferredCameraIds(cameras, options.preferredCameraId)
      startCandidates.push(...preferredCameraIds)
      startCandidates.push({ facingMode: { ideal: 'user' } })

      let lastError: unknown = null
      for (const candidate of startCandidates) {
        try {
          await scanner.start(candidate as any, config, onDetected, () => {})
          started = true
          options.onCameraReady?.()
          return
        }
        catch (error) {
          lastError = error
        }
      }

      await safeDisposeScanner(scanner, options.elementId)
      scanner = null
      throw lastError || new Error('Không thể khởi động camera.')
    },
    async stop() {
      const currentScanner = scanner
      scanner = null

      if (!currentScanner) {
        clearScannerContainer(options.elementId)
        started = false
        starting = false
        return
      }

      try {
        await safeDisposeScanner(currentScanner, options.elementId, started)
      }
      finally {
        started = false
        starting = false
      }
    },
  }
}

export interface CameraOption {
  label: string
  value: string
}

export async function listAvailableCameras(): Promise<CameraOption[]> {
  ensureCameraSupport()
  const { Html5Qrcode } = await resolveHtml5Module()
  const cameras = await resolveCameraList(Html5Qrcode)
  return cameras
    .map((camera, index) => ({
      label: camera.label || `Camera ${index + 1}`,
      value: camera.id,
    }))
}

export async function scanQrFromFile(file: File): Promise<string> {
  const { Html5Qrcode } = await resolveHtml5Module()
  const tempId = `qr-file-scan-${Math.random().toString(36).slice(2, 10)}`
  const element = document.createElement('div')
  element.id = tempId
  element.style.position = 'fixed'
  element.style.left = '-99999px'
  element.style.top = '-99999px'
  document.body.appendChild(element)

  const scanner = new Html5Qrcode(tempId, { verbose: false })
  try {
    const result = await scanner.scanFile(file, false)
    return String(result || '').trim()
  }
  finally {
    await safeDisposeScanner(scanner, tempId, false)
    element.remove()
  }
}

async function resolveHtml5Module() {
  return import('html5-qrcode')
}

async function resolveCameraList(Html5Qrcode: any) {
  ensureCameraSupport()
  let cameras = await Html5Qrcode.getCameras().catch(() => [])
  if (Array.isArray(cameras) && cameras.length > 0) {
    return cameras
  }

  const tempStream = await navigator.mediaDevices.getUserMedia({
    audio: false,
    video: { facingMode: { ideal: 'environment' } },
  }).catch(() => null)

  tempStream?.getTracks().forEach(track => track.stop())
  const nativeDevices = await navigator.mediaDevices.enumerateDevices().catch(() => [])
  const nativeCameras = nativeDevices
    .filter(device => device.kind === 'videoinput')
    .map((device, index) => ({
      id: device.deviceId,
      label: device.label || `Camera ${index + 1}`,
    }))
  if (nativeCameras.length > 0) {
    return nativeCameras
  }

  cameras = await Html5Qrcode.getCameras().catch(() => [])
  return Array.isArray(cameras) ? cameras : []
}

function resolvePreferredCameraIds(cameras: Array<{ id: string, label: string }>, preferredCameraId?: string | null) {
  if (!Array.isArray(cameras) || cameras.length === 0) {
    return []
  }

  const scored = cameras
    .map(camera => ({
      id: camera.id,
      score: camera.id === preferredCameraId
        ? 4
        : /back|rear|environment|sau/i.test(camera.label || '') ? 3 : 1,
    }))
    .sort((left, right) => right.score - left.score)

  return [...new Set(scored.map(camera => camera.id))]
}

function ensureCameraSupport() {
  if (!navigator.mediaDevices?.getUserMedia) {
    throw new Error('Trình duyệt không hỗ trợ camera.')
  }
}

async function safeDisposeScanner(scanner: any, elementId: string, shouldStop = true) {
  if (shouldStop && typeof scanner?.stop === 'function') {
    try {
      await Promise.resolve(scanner.stop())
    }
    catch {
      // Ignore stop noise when scanner is not fully started or already stopped.
    }
  }

  if (typeof scanner?.clear === 'function') {
    try {
      await Promise.resolve(scanner.clear())
    }
    catch {
      // Ignore clear noise so the modal can close or route can change cleanly.
    }
  }

  clearScannerContainer(elementId)
}

function clearScannerContainer(elementId: string) {
  const element = document.getElementById(elementId)
  if (element) {
    element.innerHTML = ''
  }
}
