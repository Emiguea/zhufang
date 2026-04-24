export const ROOM_STATUS = {
  NOT_AVAILABLE: 0,
  AVAILABLE: 1,
  RENTED: 2
}

export const ROOM_STATUS_TEXT = {
  [ROOM_STATUS.NOT_AVAILABLE]: '不可租',
  [ROOM_STATUS.AVAILABLE]: '可租',
  [ROOM_STATUS.RENTED]: '已租'
}

export const ROOM_STATUS_TAG = {
  [ROOM_STATUS.NOT_AVAILABLE]: 'danger',
  [ROOM_STATUS.AVAILABLE]: 'success',
  [ROOM_STATUS.RENTED]: 'warning'
}

export const APPOINTMENT_STATUS = {
  PENDING: 0,
  CONFIRMED: 1,
  COMPLETED: 2,
  CANCELLED: 3
}

export const APPOINTMENT_STATUS_TEXT = {
  [APPOINTMENT_STATUS.PENDING]: '待确认',
  [APPOINTMENT_STATUS.CONFIRMED]: '已确认',
  [APPOINTMENT_STATUS.COMPLETED]: '已完成',
  [APPOINTMENT_STATUS.CANCELLED]: '已取消'
}

export const APPOINTMENT_STATUS_TAG = {
  [APPOINTMENT_STATUS.PENDING]: 'warning',
  [APPOINTMENT_STATUS.CONFIRMED]: 'primary',
  [APPOINTMENT_STATUS.COMPLETED]: 'success',
  [APPOINTMENT_STATUS.CANCELLED]: 'danger'
}

export const LEASE_STATUS = {
  PENDING_AUDIT: 0,
  AUDITED: 1,
  ACTIVE: 2,
  RENEWING: 3,
  TERMINATION_REQUESTED: 4,
  TERMINATING: 5,
  TERMINATED: 6,
  REJECTED: 7,
  CANCELLED: 8
}

export const LEASE_STATUS_TEXT = {
  [LEASE_STATUS.PENDING_AUDIT]: '待审批',
  [LEASE_STATUS.AUDITED]: '已审批',
  [LEASE_STATUS.ACTIVE]: '履约中',
  [LEASE_STATUS.RENEWING]: '续约中',
  [LEASE_STATUS.TERMINATION_REQUESTED]: '退租申请',
  [LEASE_STATUS.TERMINATING]: '退租中',
  [LEASE_STATUS.TERMINATED]: '已退租',
  [LEASE_STATUS.REJECTED]: '已拒绝',
  [LEASE_STATUS.CANCELLED]: '已取消'
}

export const LEASE_STATUS_TAG = {
  [LEASE_STATUS.PENDING_AUDIT]: 'warning',
  [LEASE_STATUS.AUDITED]: 'primary',
  [LEASE_STATUS.ACTIVE]: 'success',
  [LEASE_STATUS.RENEWING]: 'primary',
  [LEASE_STATUS.TERMINATION_REQUESTED]: 'warning',
  [LEASE_STATUS.TERMINATING]: 'warning',
  [LEASE_STATUS.TERMINATED]: 'info',
  [LEASE_STATUS.REJECTED]: 'danger',
  [LEASE_STATUS.CANCELLED]: 'danger'
}

export const PAYMENT_STATUS = {
  PENDING: 0,
  PAID: 1,
  OVERDUE: 2,
  REDUCED: 3
}

export const PAYMENT_STATUS_TEXT = {
  [PAYMENT_STATUS.PENDING]: '待支付',
  [PAYMENT_STATUS.PAID]: '已支付',
  [PAYMENT_STATUS.OVERDUE]: '已逾期',
  [PAYMENT_STATUS.REDUCED]: '已减免'
}

export const PAYMENT_STATUS_TAG = {
  [PAYMENT_STATUS.PENDING]: 'warning',
  [PAYMENT_STATUS.PAID]: 'success',
  [PAYMENT_STATUS.OVERDUE]: 'danger',
  [PAYMENT_STATUS.REDUCED]: 'info'
}

export const PAYMENT_CYCLE = {
  MONTHLY: 1,
  QUARTERLY: 3,
  HALF_YEARLY: 6,
  YEARLY: 12
}

export const PAYMENT_CYCLE_TEXT = {
  [PAYMENT_CYCLE.MONTHLY]: '月付',
  [PAYMENT_CYCLE.QUARTERLY]: '季付',
  [PAYMENT_CYCLE.HALF_YEARLY]: '半年付',
  [PAYMENT_CYCLE.YEARLY]: '年付'
}

export function getRoomStatusText(status) {
  return ROOM_STATUS_TEXT[status] || '未知'
}

export function getRoomStatusTag(status) {
  return ROOM_STATUS_TAG[status] || 'info'
}

export function getAppointmentStatusText(status) {
  return APPOINTMENT_STATUS_TEXT[status] || '未知'
}

export function getAppointmentStatusTag(status) {
  return APPOINTMENT_STATUS_TAG[status] || 'info'
}

export function getLeaseStatusText(status) {
  return LEASE_STATUS_TEXT[status] || '未知'
}

export function getLeaseStatusTag(status) {
  return LEASE_STATUS_TAG[status] || 'info'
}

export function getPaymentStatusText(status) {
  return PAYMENT_STATUS_TEXT[status] || '未知'
}

export function getPaymentStatusTag(status) {
  return PAYMENT_STATUS_TAG[status] || 'info'
}

export function getPaymentCycleText(cycle) {
  return PAYMENT_CYCLE_TEXT[cycle] || '月付'
}