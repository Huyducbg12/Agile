<script setup lang="ts">
import {
  NAlert,
  NButton,
  NCard,
  NEmpty,
  NIcon,
  NModal,
  NSelect,
  NSpace,
  NTag,
} from 'naive-ui'
import { Icon } from '@iconify/vue'
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { QrcodeStream } from 'vue-qrcode-reader'
import { useQrScanner } from '@/composable/useQrScanner'
import { parseCitizenIdQr, type CitizenIdQrData } from '@/utils/parseCitizenIdQr'
import { listAvailableCameras, scanQrFromFile, type CameraOption } from '@/utils/scanner/html5QrcodeScanner'

interface Props {
  show: boolean
  title?: string
  autoClose?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  title: 'Quét CCCD bằng camera',
  autoClose: true,
})

const emit = defineEmits<{
  (e: 'update:show', value: boolean): void
  (e: 'detected', value: CitizenIdQrData): void
}>()

const fallbackElementId = `citizen-id-scanner-${Math.random().toString(36).slice(2, 10)}`
const videoRef = ref<HTMLVideoElement | null>(null)
const fileInputRef = ref<HTMLInputElement | null>(null)
const parsedData = ref<CitizenIdQrData | null>(null)
const parseError = ref('')
const cameraOptions = ref<CameraOption[]>([])
const selectedCameraId = ref<string | null>(null)
const loadingCameras = ref(false)
const scanningImage = ref(false)
const useStreamFallback = ref(false)
const streamFallbackError = ref('')
const streamCameraReady = ref(false)

let lastStreamDetectedValue = ''
let lastStreamDetectedAt = 0

const modalShow = computed({
  get: () => props.show,
  set: value => emit('update:show', value),
})

const {
  start,
  stop,
  retry,
  status,
  engine,
  usingFallback,
  errorMessage,
  hintMessage,
  isCoolingDown,
} = useQrScanner({
  videoRef,
  fallbackElementId,
  preferredCameraId: selectedCameraId,
  cooldownMs: 1800,
  onDetected: async (value) => {
    await processDetectedValue(value)
  },
})

const currentEngineLabel = computed(() => {
  if (useStreamFallback.value) {
    return 'vue-qrcode-reader'
  }
  return engine.value === 'native' ? 'BarcodeDetector' : 'html5-qrcode'
})

const displayedErrorMessage = computed(() => {
  if (useStreamFallback.value) {
    return streamFallbackError.value
  }
  return errorMessage.value
})

const isUsingLegacyFallback = computed(() => usingFallback.value && !useStreamFallback.value)

const streamConstraints = computed(() => {
  if (selectedCameraId.value) {
    return { deviceId: { exact: selectedCameraId.value } }
  }
  return { facingMode: 'environment' as const }
})

async function processDetectedValue(value: string) {
  const parsed = parseCitizenIdQr(value)
  if (!parsed) {
    parsedData.value = null
    parseError.value = 'Mã QR không hợp lệ hoặc không đọc được dữ liệu CCCD.'
    return
  }

  parsedData.value = parsed
  parseError.value = ''
  playSuccessTone()
  emit('detected', parsed)

  if (props.autoClose) {
    window.setTimeout(() => {
      modalShow.value = false
    }, 350)
  }
}

function normalizeStreamError(error: unknown) {
  const message = error instanceof Error ? error.message : String(error || '')

  if (/permission|denied|NotAllowed/i.test(message)) {
    return 'Bạn chưa cấp quyền camera cho trình duyệt.'
  }
  if (/NotFound|camera/i.test(message)) {
    return 'Không tìm thấy camera phù hợp trên thiết bị.'
  }
  if (/NotReadable|TrackStart|Could not start/i.test(message)) {
    return 'Camera đang được ứng dụng khác sử dụng hoặc đang bị khóa.'
  }
  if (/secure|https|localhost|context/i.test(message)) {
    return 'Camera chỉ hoạt động trên localhost, 127.0.0.1 hoặc https bảo mật.'
  }

  return 'Không thể khởi động camera quét CCCD.'
}

async function loadCameraChoices() {
  loadingCameras.value = true
  try {
    const cameras = await listAvailableCameras()
    cameraOptions.value = cameras
    if (!selectedCameraId.value && cameras.length > 0) {
      const preferredCamera = cameras.find(camera => /sau|back|rear|environment/i.test(camera.label))
      selectedCameraId.value = preferredCamera?.value ?? cameras[0].value
    }
  }
  catch {
    cameraOptions.value = []
  }
  finally {
    loadingCameras.value = false
  }
}

async function enableStreamFallback() {
  if (useStreamFallback.value) {
    return
  }

  useStreamFallback.value = true
  streamFallbackError.value = ''
  streamCameraReady.value = false

  try {
    await stop(true)
  }
  catch {
    // Ignore shutdown noise while switching scanner engine.
  }
}

function playSuccessTone() {
  const AudioContextCtor = window.AudioContext || (window as any).webkitAudioContext
  if (!AudioContextCtor) {
    return
  }

  const context = new AudioContextCtor()
  const oscillator = context.createOscillator()
  const gain = context.createGain()

  oscillator.type = 'sine'
  oscillator.frequency.value = 880
  gain.gain.value = 0.04

  oscillator.connect(gain)
  gain.connect(context.destination)

  oscillator.start()
  oscillator.stop(context.currentTime + 0.12)
  oscillator.onended = () => {
    context.close().catch(() => undefined)
  }
}

async function handleOpen() {
  parsedData.value = null
  parseError.value = ''
  useStreamFallback.value = false
  streamFallbackError.value = ''
  streamCameraReady.value = false
  try {
    await nextTick()
    await loadCameraChoices()
    await new Promise(resolve => window.setTimeout(resolve, 120))
    await start()
    if (errorMessage.value) {
      await enableStreamFallback()
    }
  }
  catch {
    // Scanner composable already exposes user-facing error state.
  }
}

async function handleClose() {
  try {
    modalShow.value = false
    useStreamFallback.value = false
    streamFallbackError.value = ''
    streamCameraReady.value = false
    await stop()
  }
  catch {
    // Ignore scanner shutdown noise when the modal is closing.
  }
}

async function handleRetry() {
  parsedData.value = null
  parseError.value = ''
  useStreamFallback.value = false
  streamFallbackError.value = ''
  streamCameraReady.value = false
  try {
    await loadCameraChoices()
    await retry()
    if (errorMessage.value) {
      await enableStreamFallback()
    }
  }
  catch {
    // Scanner composable already exposes user-facing error state.
  }
}

function shouldIgnoreStreamDetection(rawValue: string) {
  const now = Date.now()
  if (rawValue === lastStreamDetectedValue && now - lastStreamDetectedAt < 1800) {
    return true
  }

  lastStreamDetectedValue = rawValue
  lastStreamDetectedAt = now
  return false
}

async function handleStreamDetect(detectedCodes: Array<{ rawValue?: string }>) {
  const rawValue = detectedCodes
    ?.map(code => String(code?.rawValue || '').trim())
    .find(Boolean)

  if (!rawValue || shouldIgnoreStreamDetection(rawValue)) {
    return
  }

  await processDetectedValue(rawValue)
}

function handleStreamCameraOn() {
  streamCameraReady.value = true
  streamFallbackError.value = ''
}

function handleStreamCameraOff() {
  streamCameraReady.value = false
}

function handleStreamError(error: unknown) {
  streamCameraReady.value = false
  streamFallbackError.value = normalizeStreamError(error)
}

function handleChooseImage() {
  fileInputRef.value?.click()
}

async function handleImageChange(event: Event) {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  target.value = ''
  if (!file) {
    return
  }

  scanningImage.value = true
  parsedData.value = null
  parseError.value = ''

  try {
    const rawValue = await scanQrFromFile(file)
    if (!rawValue) {
      parseError.value = 'Không đọc được QR từ ảnh đã chọn.'
      return
    }

    await processDetectedValue(rawValue)
  }
  catch {
    parseError.value = 'Không đọc được QR từ ảnh đã chọn.'
  }
  finally {
    scanningImage.value = false
  }
}

watch(
  () => props.show,
  async (value) => {
    if (value) {
      await handleOpen()
      return
    }

    try {
      await stop()
    }
    catch {
      // Ignore scanner shutdown noise during modal close or route change.
    }
  },
  { flush: 'post' },
)

watch(
  () => errorMessage.value,
  async (message) => {
    if (!props.show || !message || useStreamFallback.value) {
      return
    }

    await enableStreamFallback()
  },
)

onMounted(() => {
  if (props.show) {
    void handleOpen()
  }
})

onUnmounted(() => {
  useStreamFallback.value = false
  void stop()
})
</script>

<template>
  <NModal
    v-model:show="modalShow"
    preset="card"
    class="max-w-4xl"
    style="width: min(92vw, 920px)"
    segmented
    :title="title"
    :mask-closable="false"
    @close="handleClose"
  >
    <div class="flex flex-col gap-4">
      <NSpace align="center" justify="space-between">
        <NSpace>
          <NTag size="small" type="info" bordered>
            {{ currentEngineLabel }}
          </NTag>
          <NTag v-if="status === 'scanning'" size="small" type="success" bordered>
            Đang quét realtime
          </NTag>
          <NTag v-if="isCoolingDown" size="small" type="warning" bordered>
            Chống quét trùng
          </NTag>
        </NSpace>
        <span class="text-xs text-slate-500">
          Ưu tiên quét QR CCCD bằng camera sau và nhận dữ liệu ngay khi phát hiện.
        </span>
      </NSpace>

      <NAlert v-if="hintMessage" type="info" :show-icon="false">
        {{ hintMessage }}
      </NAlert>

      <NAlert v-if="useStreamFallback" type="info" :show-icon="false">
        {{
          streamCameraReady
            ? 'Camera thay thế đã mở thành công bằng `vue-qrcode-reader`.'
            : 'Đang dùng chế độ camera thay thế `vue-qrcode-reader` để tăng khả năng tương thích.'
        }}
      </NAlert>

      <NAlert v-if="status === 'requesting-permission'" type="info" :show-icon="false">
        Đang xin quyền camera và khởi động camera quét CCCD.
      </NAlert>

      <NAlert v-if="isUsingLegacyFallback" type="warning" :show-icon="false">
        Trình duyệt không hỗ trợ native scanner nên hệ thống đang tự động fallback sang `html5-qrcode`.
      </NAlert>

      <NAlert v-if="displayedErrorMessage" type="error">
        {{ displayedErrorMessage }}
      </NAlert>

      <NAlert v-if="parseError" type="warning">
        {{ parseError }}
      </NAlert>

      <div class="grid gap-3 lg:grid-cols-[1fr_auto]">
        <NSelect
          v-model:value="selectedCameraId"
          :options="cameraOptions"
          :loading="loadingCameras"
          clearable
          placeholder="Chọn camera thủ công nếu browser không tự mở đúng camera"
        />
        <input
          ref="fileInputRef"
          type="file"
          accept="image/*"
          class="hidden"
          @change="handleImageChange"
        >
        <NButton secondary :loading="scanningImage" @click="handleChooseImage">
          Quét từ ảnh CCCD
        </NButton>
      </div>

      <div class="scanner-shell">
        <QrcodeStream
          v-if="useStreamFallback"
          class="scanner-video"
          :paused="!props.show"
          :constraints="streamConstraints"
          @detect="handleStreamDetect"
          @camera-on="handleStreamCameraOn"
          @camera-off="handleStreamCameraOff"
          @error="handleStreamError"
        />
        <video
          v-else
          ref="videoRef"
          class="scanner-video"
          autoplay
          muted
          playsinline
        />
        <div
          v-if="!useStreamFallback && engine === 'fallback'"
          :id="fallbackElementId"
          class="scanner-video"
        />

        <div class="scanner-mask">
          <div class="scanner-frame">
            <span class="scanner-corner scanner-corner--tl" />
            <span class="scanner-corner scanner-corner--tr" />
            <span class="scanner-corner scanner-corner--bl" />
            <span class="scanner-corner scanner-corner--br" />
            <div class="scanner-line" />
          </div>
        </div>
      </div>

      <div class="grid gap-4 lg:grid-cols-[1.2fr_0.8fr]">
        <NCard title="Trạng thái quét" size="small">
          <div class="grid gap-2 text-sm text-slate-600">
            <div>1. Mở camera nhanh và giữ mã QR trong khung trung tâm.</div>
            <div>2. Nếu không nhận được mã, hãy đổi camera hoặc dùng nút quét từ ảnh.</div>
            <div>3. Khi quét thành công, dữ liệu sẽ tự điền ngay vào form.</div>
          </div>
        </NCard>

        <NCard title="Dữ liệu vừa nhận" size="small">
          <div v-if="parsedData" class="grid gap-2 text-sm">
            <div><strong>CCCD:</strong> {{ parsedData.citizenIdentifyCard }}</div>
            <div><strong>Họ tên:</strong> {{ parsedData.fullName }}</div>
            <div><strong>Ngày sinh:</strong> {{ parsedData.birthday }}</div>
            <div><strong>Giới tính:</strong> {{ parsedData.gender === 'NAM' ? 'Nam' : 'Nữ' }}</div>
            <div><strong>Địa chỉ:</strong> {{ parsedData.address || '---' }}</div>
          </div>
          <NEmpty v-else size="small" description="Chưa có dữ liệu CCCD được nhận" />
        </NCard>
      </div>
    </div>

    <template #footer>
      <div class="flex justify-end gap-3">
        <NButton @click="handleClose">
          Đóng
        </NButton>
        <NButton secondary type="primary" @click="handleRetry">
          <template #icon>
            <NIcon>
              <Icon icon="carbon:renew" />
            </NIcon>
          </template>
          Quét lại
        </NButton>
      </div>
    </template>
  </NModal>
</template>

<style scoped>
.scanner-shell {
  position: relative;
  overflow: hidden;
  border-radius: 20px;
  background: linear-gradient(145deg, #020617, #0f172a);
  min-height: 360px;
}

.scanner-video {
  min-height: 360px;
  width: 100%;
  object-fit: cover;
  background: radial-gradient(circle at center, rgba(14, 165, 233, 0.12), rgba(15, 23, 42, 0.98));
}

.scanner-mask {
  position: absolute;
  inset: 0;
  display: grid;
  place-items: center;
  pointer-events: none;
  background:
    linear-gradient(to right, rgba(2, 6, 23, 0.55) calc(50% - 150px), transparent calc(50% - 150px), transparent calc(50% + 150px), rgba(2, 6, 23, 0.55) calc(50% + 150px)),
    linear-gradient(to bottom, rgba(2, 6, 23, 0.55) calc(50% - 150px), transparent calc(50% - 150px), transparent calc(50% + 150px), rgba(2, 6, 23, 0.55) calc(50% + 150px));
}

.scanner-frame {
  position: relative;
  width: min(300px, 72vw);
  height: min(300px, 72vw);
  border-radius: 24px;
  border: 1px solid rgba(148, 163, 184, 0.35);
  box-shadow: 0 0 0 1px rgba(56, 189, 248, 0.15), 0 18px 48px rgba(15, 118, 110, 0.15);
  overflow: hidden;
}

.scanner-corner {
  position: absolute;
  width: 36px;
  height: 36px;
  border-color: #38bdf8;
  border-style: solid;
  border-width: 0;
}

.scanner-corner--tl {
  top: 0;
  left: 0;
  border-top-width: 4px;
  border-left-width: 4px;
}

.scanner-corner--tr {
  top: 0;
  right: 0;
  border-top-width: 4px;
  border-right-width: 4px;
}

.scanner-corner--bl {
  bottom: 0;
  left: 0;
  border-bottom-width: 4px;
  border-left-width: 4px;
}

.scanner-corner--br {
  right: 0;
  bottom: 0;
  border-right-width: 4px;
  border-bottom-width: 4px;
}

.scanner-line {
  position: absolute;
  inset-inline: 18px;
  top: 24px;
  height: 3px;
  border-radius: 999px;
  background: linear-gradient(90deg, rgba(14, 165, 233, 0), #38bdf8, rgba(14, 165, 233, 0));
  box-shadow: 0 0 14px rgba(56, 189, 248, 0.85);
  animation: scan-line 2.1s ease-in-out infinite;
}

@keyframes scan-line {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(228px);
  }
}
</style>
