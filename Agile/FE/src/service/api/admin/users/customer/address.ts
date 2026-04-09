import request from '@/service/request'
import { API_URL } from '@/constants/url'

const API_ADMIN_ADDRESS = `${API_URL}/admin/dia-chi`

export interface Address {
  id?: string
  provinceCity: string
  district?: string
  wardCommune: string
  addressDetail: string
  isDefault?: boolean
  createdDate?: number
  modifiedDate?: number
}

function createEmptyAddressResponse() {
  return Promise.resolve({
    data: {
      data: [] as Address[],
    },
  })
}

export function getAddressesByCustomer(customerId: string) {
  if (!customerId) {
    return createEmptyAddressResponse()
  }

  // POS route is not part of the active admin shell yet.
  // Keep a safe compatibility wrapper here so leftover imports from the reference project
  // do not break the current frontend while the dedicated customer-address API is unfinished.
  return createEmptyAddressResponse()
}

export function createAddress(_customerId: string, address: Address) {
  return request.post(`${API_ADMIN_ADDRESS}/add-update`, address)
}

export function updateAddress(_customerId: string, _addressId: string, address: Address) {
  return request.post(`${API_ADMIN_ADDRESS}/add-update`, address)
}

export function deleteAddress(_customerId: string, addressId: string) {
  return request.post(`${API_ADMIN_ADDRESS}/delete/${addressId}`)
}

export function setDefaultAddress(_customerId: string, _addressId: string) {
  return Promise.resolve()
}
