export interface Hotel {
  id: number
  name: string
  address: string | null
  city: string | null
  country: string | null
  phone: string | null
  createdAt: string
  updatedAt: string
}

export interface HotelInput {
  name: string
  address: string
  city: string
  country: string
  phone: string
}

export interface Guest {
  id: number
  hotelId: number
  hotelName: string
  firstName: string
  lastName: string
  voucherNumber: string
  checkInDate: string | null
  checkOutDate: string | null
  createdAt: string
  updatedAt: string
}

export interface GuestInput {
  hotelId: number | undefined
  firstName: string
  lastName: string
  voucherNumber: string
  checkInDate: string | null
  checkOutDate: string | null
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}
