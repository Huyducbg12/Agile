import dayjs from 'dayjs'
import customParseFormat from 'dayjs/plugin/customParseFormat'
import { normalizeCitizenIdentifyCard, normalizeTextInput } from './user-form'

dayjs.extend(customParseFormat)

export interface CitizenIdQrData {
  rawValue: string
  citizenIdentifyCard: string
  oldIdentityCard?: string
  fullName: string
  birthday: string
  gender: 'NAM' | 'NU' | null
  address: string
  issueDate?: string
}

function toTitleCase(value: string): string {
  return normalizeTextInput(value)
    .toLowerCase()
    .split(' ')
    .filter(Boolean)
    .map(part => part.charAt(0).toUpperCase() + part.slice(1))
    .join(' ')
}

function parseCitizenDate(value: string | null | undefined): string {
  const normalized = normalizeTextInput(value)
  const formats = ['DDMMYYYY', 'DD/MM/YYYY', 'D/M/YYYY', 'YYYY-MM-DD']

  for (const format of formats) {
    const parsed = dayjs(normalized, format, true)
    if (parsed.isValid()) {
      return parsed.format('YYYY-MM-DD')
    }
  }

  const fallback = dayjs(normalized)
  return fallback.isValid() ? fallback.format('YYYY-MM-DD') : ''
}

function normalizeGender(value: string | null | undefined): 'NAM' | 'NU' | null {
  const normalized = normalizeTextInput(value).toUpperCase()
  if (!normalized) {
    return null
  }

  if (['NAM', 'MALE', 'M'].includes(normalized)) {
    return 'NAM'
  }

  if (['NU', 'NỮ', 'FEMALE', 'F'].includes(normalized)) {
    return 'NU'
  }

  return null
}

function mapFields(parts: string[]) {
  if (parts.length >= 7) {
    return {
      citizenIdentifyCard: parts[0],
      oldIdentityCard: parts[1],
      fullName: parts[2],
      birthday: parts[3],
      gender: parts[4],
      address: parts[5],
      issueDate: parts[6],
    }
  }

  if (parts.length >= 6) {
    return {
      citizenIdentifyCard: parts[0],
      oldIdentityCard: '',
      fullName: parts[1],
      birthday: parts[2],
      gender: parts[3],
      address: parts[4],
      issueDate: parts[5],
    }
  }

  return null
}

export function parseCitizenIdQr(rawValue: string | null | undefined): CitizenIdQrData | null {
  const normalizedRaw = normalizeTextInput(rawValue)
  if (!normalizedRaw) {
    return null
  }

  const parts = normalizedRaw
    .replace(/\n+/g, '|')
    .split('|')
    .map(part => normalizeTextInput(part))
    .filter(Boolean)

  const mapped = mapFields(parts)
  if (!mapped) {
    return null
  }

  const citizenIdentifyCard = normalizeCitizenIdentifyCard(mapped.citizenIdentifyCard)
  const birthday = parseCitizenDate(mapped.birthday)
  const fullName = toTitleCase(mapped.fullName)
  const address = normalizeTextInput(mapped.address)
  const issueDate = parseCitizenDate(mapped.issueDate)

  if (!/^\d{9,12}$/.test(citizenIdentifyCard) || !fullName || !birthday) {
    return null
  }

  return {
    rawValue: normalizedRaw,
    citizenIdentifyCard,
    oldIdentityCard: normalizeCitizenIdentifyCard(mapped.oldIdentityCard),
    fullName,
    birthday,
    gender: normalizeGender(mapped.gender),
    address,
    issueDate: issueDate || undefined,
  }
}
