import dayjs from 'dayjs'

export function calculateAge(value: string | number | Date | null | undefined): number | null {
  if (!value) {
    return null
  }

  const birthday = dayjs(value)
  if (!birthday.isValid()) {
    return null
  }

  return dayjs().diff(birthday, 'year')
}

export function isFutureDate(value: string | number | Date | null | undefined): boolean {
  if (!value) {
    return false
  }

  const birthday = dayjs(value)
  return birthday.isValid() ? birthday.isAfter(dayjs(), 'day') : false
}

export function isOlderThan(value: string | number | Date | null | undefined, minimumAgeExclusive: number): boolean {
  const age = calculateAge(value)
  return age !== null && age > minimumAgeExclusive
}

export function getMinimumAgeMessage(value: string | number | Date | null | undefined, minimumAgeExclusive: number, subject = 'Người dùng'): string | null {
  if (!value) {
    return null
  }

  if (isFutureDate(value)) {
    return 'Ngày sinh không được ở tương lai.'
  }

  if (!isOlderThan(value, minimumAgeExclusive)) {
    return `${subject} phải lớn hơn ${minimumAgeExclusive} tuổi.`
  }

  return null
}
