<script setup lang="ts">
import type { FormError, TableColumn } from '@nuxt/ui'
import type { Guest, Hotel, NotificationChannel, NotificationResult, PageResponse } from '~/types'

const api = useApi()
const toast = useToast()

// ---- List state (server-side sorting / filtering / pagination) ----
const page = ref(1) // 1-based for the UI
const size = ref(10)
const sortField = ref<'checkInDate' | 'checkOutDate' | 'voucherNumber'>('checkInDate')
const sortDir = ref<'asc' | 'desc'>('asc')

// raw inputs + debounced filter values
const lastNameInput = ref('')
const voucherInput = ref('')
const lastName = ref('')
const voucherNumber = ref('')
let t1: ReturnType<typeof setTimeout>
let t2: ReturnType<typeof setTimeout>
watch(lastNameInput, (v) => {
  clearTimeout(t1)
  t1 = setTimeout(() => { lastName.value = v; page.value = 1 }, 300)
})
watch(voucherInput, (v) => {
  clearTimeout(t2)
  t2 = setTimeout(() => { voucherNumber.value = v; page.value = 1 }, 300)
})

const query = computed(() => {
  const q: Record<string, string | number> = {
    page: page.value - 1,
    size: size.value,
    sort: `${sortField.value},${sortDir.value}`
  }
  if (lastName.value) q.lastName = lastName.value
  if (voucherNumber.value) q.voucherNumber = voucherNumber.value
  return q
})

const { data, status, refresh } = await useAsyncData(
  'guests',
  () => api<PageResponse<Guest>>('/api/guests', { query: query.value }),
  { watch: [query] }
)

const guests = computed(() => data.value?.content ?? [])
const total = computed(() => data.value?.totalElements ?? 0)

function toggleSort(field: typeof sortField.value) {
  if (sortField.value === field) {
    sortDir.value = sortDir.value === 'asc' ? 'desc' : 'asc'
  } else {
    sortField.value = field
    sortDir.value = 'asc'
  }
  page.value = 1
}

function sortIcon(field: typeof sortField.value) {
  if (sortField.value !== field) return 'i-lucide-arrow-up-down'
  return sortDir.value === 'asc' ? 'i-lucide-arrow-up-narrow-wide' : 'i-lucide-arrow-down-wide-narrow'
}

function sortHint(field: typeof sortField.value, label: string) {
  if (sortField.value !== field) return `${label}: sıralamak için tıklayın`
  return sortDir.value === 'asc'
    ? `${label}: artan (küçükten büyüğe) — azalana çevirmek için tıklayın`
    : `${label}: azalan (büyükten küçüğe) — artana çevirmek için tıklayın`
}

const columns: TableColumn<Guest>[] = [
  { id: 'name', header: 'Ad Soyad' },
  { accessorKey: 'hotelName', header: 'Otel' },
  { accessorKey: 'voucherNumber', header: 'Voucher' },
  { accessorKey: 'checkInDate', header: 'Giriş' },
  { accessorKey: 'checkOutDate', header: 'Çıkış' },
  { id: 'actions', header: '' }
]

// ---- Hotels for the select ----
const { data: hotels, refresh: refreshHotels } = await useAsyncData(
  'guest-hotels',
  () => api<Hotel[]>('/api/hotels')
)
const hotelOptions = computed(() => (hotels.value ?? []).map(h => ({ label: h.name, value: h.id })))

// ---- Create / Edit modal ----
const formOpen = ref(false)
const editing = ref<Guest | null>(null)
const saving = ref(false)

interface FormState {
  hotelId: number | undefined
  firstName: string
  lastName: string
  voucherNumber: string
  checkInDate: string
  checkOutDate: string
  email: string
  phone: string
}
const emptyForm = (): FormState => ({
  hotelId: undefined, firstName: '', lastName: '', voucherNumber: '', checkInDate: '', checkOutDate: '', email: '', phone: ''
})
const form = reactive<FormState>(emptyForm())

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
const PHONE_RE = /^\+?[0-9\s()\-]{7,20}$/

async function openCreate() {
  editing.value = null
  Object.assign(form, emptyForm())
  await refreshHotels()
  formOpen.value = true
}

async function openEdit(g: Guest) {
  editing.value = g
  Object.assign(form, {
    hotelId: g.hotelId,
    firstName: g.firstName,
    lastName: g.lastName,
    voucherNumber: g.voucherNumber,
    checkInDate: g.checkInDate ?? '',
    checkOutDate: g.checkOutDate ?? '',
    email: g.email ?? '',
    phone: g.phone ?? ''
  })
  await refreshHotels()
  formOpen.value = true
}

function validate(state: FormState): FormError[] {
  const errors: FormError[] = []
  if (!state.hotelId) errors.push({ name: 'hotelId', message: 'Otel seçiniz' })
  if (!state.firstName?.trim()) errors.push({ name: 'firstName', message: 'Ad zorunludur' })
  if (!state.lastName?.trim()) errors.push({ name: 'lastName', message: 'Soyad zorunludur' })
  if (!state.voucherNumber?.trim()) errors.push({ name: 'voucherNumber', message: 'Voucher zorunludur' })
  if (state.checkInDate && state.checkOutDate && state.checkOutDate < state.checkInDate) {
    errors.push({ name: 'checkOutDate', message: 'Çıkış tarihi girişten önce olamaz' })
  }
  if (state.email?.trim() && !EMAIL_RE.test(state.email.trim())) {
    errors.push({ name: 'email', message: 'Geçerli bir e-posta girin' })
  }
  if (state.phone?.trim() && !PHONE_RE.test(state.phone.trim())) {
    errors.push({ name: 'phone', message: 'Geçerli bir telefon girin (7-20 hane; + ( ) - ve boşluk)' })
  }
  return errors
}

async function onSubmit() {
  saving.value = true
  try {
    const payload = {
      hotelId: form.hotelId,
      firstName: form.firstName,
      lastName: form.lastName,
      voucherNumber: form.voucherNumber,
      checkInDate: form.checkInDate || null,
      checkOutDate: form.checkOutDate || null,
      email: form.email?.trim() || null,
      phone: form.phone?.trim() || null
    }
    if (editing.value) {
      await api(`/api/guests/${editing.value.id}`, { method: 'PUT', body: payload })
      toast.add({ title: 'Misafir güncellendi', icon: 'i-lucide-check', color: 'success' })
    } else {
      await api('/api/guests', { method: 'POST', body: payload })
      toast.add({ title: 'Misafir eklendi', icon: 'i-lucide-check', color: 'success' })
    }
    formOpen.value = false
    await refresh()
  } catch (e: unknown) {
    toast.add({ title: 'İşlem başarısız', description: apiError(e), color: 'error' })
  } finally {
    saving.value = false
  }
}

// ---- Delete ----
const deleteOpen = ref(false)
const deleting = ref<Guest | null>(null)
const deleteLoading = ref(false)

function askDelete(g: Guest) {
  deleting.value = g
  deleteOpen.value = true
}

async function confirmDelete() {
  if (!deleting.value) return
  deleteLoading.value = true
  try {
    await api(`/api/guests/${deleting.value.id}`, { method: 'DELETE' })
    toast.add({ title: 'Misafir silindi', icon: 'i-lucide-check', color: 'success' })
    deleteOpen.value = false
    await refresh()
  } catch (e: unknown) {
    toast.add({ title: 'Silinemedi', description: apiError(e), color: 'error' })
  } finally {
    deleteLoading.value = false
  }
}

// ---- Notification (email / SMS) ----
const notifyOpen = ref(false)
const notifying = ref<Guest | null>(null)
const notifyChannel = ref<NotificationChannel>('EMAIL')
const notifyMessage = ref('')
const notifySending = ref(false)

const channelOptions = [
  { label: 'E-posta', value: 'EMAIL' },
  { label: 'SMS', value: 'SMS' }
]

const notifyRecipientMissing = computed(() =>
  (notifyChannel.value === 'EMAIL' && !notifying.value?.email)
  || (notifyChannel.value === 'SMS' && !notifying.value?.phone)
)

function openNotify(g: Guest) {
  notifying.value = g
  notifyChannel.value = g.email ? 'EMAIL' : (g.phone ? 'SMS' : 'EMAIL')
  notifyMessage.value = ''
  notifyOpen.value = true
}

async function sendNotification() {
  if (!notifying.value || !notifyMessage.value.trim()) return
  notifySending.value = true
  try {
    const res = await api<NotificationResult>(`/api/guests/${notifying.value.id}/notifications`, {
      method: 'POST',
      body: { channel: notifyChannel.value, message: notifyMessage.value.trim() }
    })
    notifyOpen.value = false
    toast.add({
      title: 'Bildirim gönderildi',
      description: `${res.channel === 'EMAIL' ? 'E-posta' : 'SMS'} ${res.recipient} adresine gönderildi. (Not: gerçek gönderim ileride entegre edilecek.)`,
      icon: 'i-lucide-check',
      color: 'success'
    })
  } catch (e: unknown) {
    toast.add({ title: 'Gönderilemedi', description: apiError(e), color: 'error' })
  } finally {
    notifySending.value = false
  }
}

function apiError(e: unknown): string {
  const err = e as { data?: { message?: string }, message?: string }
  return err?.data?.message || err?.message || 'Bilinmeyen hata'
}
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <div>
        <h1 class="text-2xl font-bold">
          Misafirler
        </h1>
        <p class="text-muted">
          Konaklayan misafirleri yönetin
        </p>
      </div>
      <UButton icon="i-lucide-plus" label="Yeni Misafir" @click="openCreate" />
    </div>

    <!-- Filters -->
    <div class="flex flex-col sm:flex-row gap-3">
      <UInput
        v-model="lastNameInput"
        icon="i-lucide-search"
        placeholder="Soyisme göre ara"
        class="sm:w-64"
      />
      <UInput
        v-model="voucherInput"
        icon="i-lucide-ticket"
        placeholder="Voucher numarasına göre ara"
        class="sm:w-72"
      />
    </div>

    <UTable
      :data="guests"
      :columns="columns"
      :loading="status === 'pending'"
      class="border border-default rounded-lg"
    >
      <template #name-cell="{ row }">
        {{ row.original.firstName }} {{ row.original.lastName }}
      </template>

      <template #voucherNumber-header>
        <UTooltip :text="sortHint('voucherNumber', 'Voucher')">
          <UButton
            :icon="sortIcon('voucherNumber')"
            trailing
            :color="sortField === 'voucherNumber' ? 'primary' : 'neutral'"
            variant="ghost"
            size="xs"
            label="Voucher"
            class="-mx-2"
            @click="toggleSort('voucherNumber')"
          />
        </UTooltip>
      </template>
      <template #checkInDate-header>
        <UTooltip :text="sortHint('checkInDate', 'Giriş')">
          <UButton
            :icon="sortIcon('checkInDate')"
            trailing
            :color="sortField === 'checkInDate' ? 'primary' : 'neutral'"
            variant="ghost"
            size="xs"
            label="Giriş"
            class="-mx-2"
            @click="toggleSort('checkInDate')"
          />
        </UTooltip>
      </template>
      <template #checkOutDate-header>
        <UTooltip :text="sortHint('checkOutDate', 'Çıkış')">
          <UButton
            :icon="sortIcon('checkOutDate')"
            trailing
            :color="sortField === 'checkOutDate' ? 'primary' : 'neutral'"
            variant="ghost"
            size="xs"
            label="Çıkış"
            class="-mx-2"
            @click="toggleSort('checkOutDate')"
          />
        </UTooltip>
      </template>

      <template #checkInDate-cell="{ row }">
        {{ row.original.checkInDate || '—' }}
      </template>
      <template #checkOutDate-cell="{ row }">
        {{ row.original.checkOutDate || '—' }}
      </template>

      <template #actions-cell="{ row }">
        <div class="flex justify-end gap-1">
          <UTooltip text="Bildirim gönder">
            <UButton
              icon="i-lucide-bell"
              size="xs"
              color="primary"
              variant="ghost"
              aria-label="Bildirim gönder"
              @click="openNotify(row.original)"
            />
          </UTooltip>
          <UButton
            icon="i-lucide-pencil"
            size="xs"
            color="neutral"
            variant="ghost"
            aria-label="Düzenle"
            @click="openEdit(row.original)"
          />
          <UButton
            icon="i-lucide-trash-2"
            size="xs"
            color="error"
            variant="ghost"
            aria-label="Sil"
            @click="askDelete(row.original)"
          />
        </div>
      </template>
    </UTable>

    <div class="flex items-center justify-between">
      <p class="text-sm text-muted">
        Toplam {{ total }} misafir
      </p>
      <UPagination
        v-model:page="page"
        :total="total"
        :items-per-page="size"
        :sibling-count="1"
      />
    </div>

    <!-- Create / Edit -->
    <UModal v-model:open="formOpen" :title="editing ? 'Misafir Düzenle' : 'Yeni Misafir'">
      <template #body>
        <UForm id="guest-form" :state="form" :validate="validate" class="space-y-4" @submit="onSubmit">
          <UFormField label="Otel" name="hotelId" required>
            <USelect
              v-model="form.hotelId"
              :items="hotelOptions"
              placeholder="Otel seçin"
              class="w-full"
            />
          </UFormField>
          <div class="grid grid-cols-2 gap-4">
            <UFormField label="Ad" name="firstName" required>
              <UInput v-model="form.firstName" class="w-full" placeholder="Misafirin adı" />
            </UFormField>
            <UFormField label="Soyad" name="lastName" required>
              <UInput v-model="form.lastName" class="w-full" placeholder="Misafirin soyadı" />
            </UFormField>
          </div>
          <UFormField label="Voucher No" name="voucherNumber" required>
            <UInput v-model="form.voucherNumber" class="w-full" placeholder="Örn. VCH-1024" />
          </UFormField>
          <div class="grid grid-cols-2 gap-4">
            <UFormField label="Giriş Tarihi" name="checkInDate">
              <UInput v-model="form.checkInDate" type="date" class="w-full" />
            </UFormField>
            <UFormField label="Çıkış Tarihi" name="checkOutDate">
              <UInput v-model="form.checkOutDate" type="date" class="w-full" />
            </UFormField>
          </div>
          <div class="grid grid-cols-2 gap-4">
            <UFormField label="E-posta" name="email">
              <UInput v-model="form.email" type="email" class="w-full" placeholder="ornek@eposta.com" />
            </UFormField>
            <UFormField label="Telefon" name="phone">
              <UInput v-model="form.phone" class="w-full" inputmode="tel" placeholder="+90 5xx xxx xx xx" />
            </UFormField>
          </div>
        </UForm>
      </template>
      <template #footer>
        <div class="flex justify-end gap-2 w-full">
          <UButton color="neutral" variant="ghost" label="İptal" @click="formOpen = false" />
          <UButton type="submit" form="guest-form" :loading="saving" label="Kaydet" />
        </div>
      </template>
    </UModal>

    <!-- Delete confirm -->
    <UModal v-model:open="deleteOpen" title="Misafiri sil">
      <template #body>
        <p>
          <strong>{{ deleting?.firstName }} {{ deleting?.lastName }}</strong> kaydını silmek istediğinize emin misiniz?
        </p>
      </template>
      <template #footer>
        <div class="flex justify-end gap-2 w-full">
          <UButton color="neutral" variant="ghost" label="İptal" @click="deleteOpen = false" />
          <UButton color="error" :loading="deleteLoading" label="Sil" @click="confirmDelete" />
        </div>
      </template>
    </UModal>

    <!-- Notification -->
    <UModal v-model:open="notifyOpen" title="Bildirim gönder">
      <template #body>
        <div class="space-y-4">
          <p class="text-sm text-muted">
            <strong>{{ notifying?.firstName }} {{ notifying?.lastName }}</strong> misafirine bildirim gönder.
          </p>
          <UFormField label="Kanal" name="channel">
            <USelect v-model="notifyChannel" :items="channelOptions" class="w-full" />
          </UFormField>
          <p v-if="notifyRecipientMissing" class="text-sm text-error">
            Bu misafirin {{ notifyChannel === 'EMAIL' ? 'e-posta adresi' : 'telefon numarası' }} yok. Önce düzenleyip ekleyin.
          </p>
          <p v-else class="text-sm text-muted">
            Alıcı: <strong>{{ notifyChannel === 'EMAIL' ? notifying?.email : notifying?.phone }}</strong>
          </p>
          <UFormField label="Mesaj" name="message">
            <UTextarea v-model="notifyMessage" :rows="4" class="w-full" placeholder="Göndermek istediğiniz mesaj" />
          </UFormField>
          <p class="text-xs text-muted">
            Not: Şu an gerçek e-posta/SMS gönderimi yapılmıyor; entegrasyon ileride eklenecek.
          </p>
        </div>
      </template>
      <template #footer>
        <div class="flex justify-end gap-2 w-full">
          <UButton color="neutral" variant="ghost" label="İptal" @click="notifyOpen = false" />
          <UButton
            :loading="notifySending"
            :disabled="notifyRecipientMissing || !notifyMessage.trim()"
            label="Gönder"
            @click="sendNotification"
          />
        </div>
      </template>
    </UModal>
  </div>
</template>
