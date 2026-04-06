const CUSTOMER_META_MARKER = '[TECHFLOW_CUSTOMER_META]'
const CUSTOMER_META_CCCD = 'CCCD'
const CUSTOMER_META_ADDRESS = 'DIA_CHI'

export function normalizeTextInput(value: string | null | undefined): string {
  return (value || '')
    .replace(/\s+/g, ' ')
    .trim()
}

export function normalizePhoneNumber(value: string | null | undefined): string {
  return (value || '')
    .replace(/\s+/g, '')
    .replace(/[^\d]/g, '')
}

export function normalizeCitizenIdentifyCard(value: string | null | undefined): string {
  return (value || '')
    .replace(/\s+/g, '')
    .replace(/[^\d]/g, '')
}

export function normalizeEmailValue(value: string | null | undefined): string {
  return normalizeTextInput(value).toLowerCase()
}

export function hasMeaningfulText(value: string | null | undefined): boolean {
  return /\p{L}|\d/u.test(normalizeTextInput(value))
}

export function isValidVietnamPhone(value: string | null | undefined): boolean {
  return /^(03|05|07|08|09)[0-9]{8}$/.test(normalizePhoneNumber(value))
}

export function isValidCitizenIdentifyCard(value: string | null | undefined): boolean {
  return /^\d{12}$/.test(normalizeCitizenIdentifyCard(value))
}

export function extractCustomerMeta(value: string | null | undefined) {
  const content = value || ''
  const markerIndex = content.indexOf(CUSTOMER_META_MARKER)

  if (markerIndex < 0) {
    return {
      note: normalizeTextInput(content),
      citizenIdentifyCard: '',
      address: '',
    }
  }

  const note = normalizeTextInput(content.slice(0, markerIndex))
  const metaText = content.slice(markerIndex + CUSTOMER_META_MARKER.length)
  const lines = metaText
    .split('\n')
    .map(line => normalizeTextInput(line))
    .filter(Boolean)

  let citizenIdentifyCard = ''
  let address = ''

  lines.forEach((line) => {
    if (line.startsWith(`${CUSTOMER_META_CCCD}:`)) {
      citizenIdentifyCard = normalizeCitizenIdentifyCard(line.slice(CUSTOMER_META_CCCD.length + 1))
    }
    if (line.startsWith(`${CUSTOMER_META_ADDRESS}:`)) {
      address = normalizeTextInput(line.slice(CUSTOMER_META_ADDRESS.length + 1))
    }
  })

  return {
    note,
    citizenIdentifyCard,
    address,
  }
}

export function buildCustomerDescription(note: string | null | undefined, citizenIdentifyCard: string | null | undefined, address: string | null | undefined): string {
  const cleanedNote = normalizeTextInput(note)
  const cleanedCitizenId = normalizeCitizenIdentifyCard(citizenIdentifyCard)
  const cleanedAddress = normalizeTextInput(address)

  const metaLines = [
    cleanedCitizenId ? `${CUSTOMER_META_CCCD}: ${cleanedCitizenId}` : '',
    cleanedAddress ? `${CUSTOMER_META_ADDRESS}: ${cleanedAddress}` : '',
  ].filter(Boolean)

  if (!metaLines.length) {
    return cleanedNote
  }

  return [cleanedNote, CUSTOMER_META_MARKER, ...metaLines]
    .filter(Boolean)
    .join('\n')
}
