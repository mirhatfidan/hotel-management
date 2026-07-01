<script setup lang="ts">
import type { FormError, TableColumn } from '@nuxt/ui'
import type { Hotel, HotelInput } from '~/types'

const api = useApi()
const toast = useToast()

const { data: hotels, status, refresh } = await useAsyncData(
  'hotels',
  () => api<Hotel[]>('/api/hotels')
)

const columns: TableColumn<Hotel>[] = [
  { accessorKey: 'name', header: 'Ad' },
  { accessorKey: 'city', header: 'Şehir' },
  { accessorKey: 'country', header: 'Ülke' },
  { accessorKey: 'phone', header: 'Telefon' },
  { id: 'actions', header: '' }
]

// ---- Create / Edit modal ----
const formOpen = ref(false)
const editing = ref<Hotel | null>(null)
const saving = ref(false)
const emptyForm = (): HotelInput => ({ name: '', address: '', city: '', country: '', phone: '' })
const form = reactive<HotelInput>(emptyForm())

const PHONE_RE = /^\+?[0-9\s()\-]{7,20}$/

// Block invalid characters (letters, symbols) from being typed or pasted into the phone field.
// Using beforeinput keeps the input value and the model in sync (preventing the change entirely).
function onPhoneBeforeInput(e: Event) {
  const ev = e as InputEvent
  if (ev.data && /[^0-9+()\-\s]/.test(ev.data)) {
    e.preventDefault()
  }
}

function openCreate() {
  editing.value = null
  Object.assign(form, emptyForm())
  formOpen.value = true
}

function openEdit(hotel: Hotel) {
  editing.value = hotel
  Object.assign(form, {
    name: hotel.name,
    address: hotel.address ?? '',
    city: hotel.city ?? '',
    country: hotel.country ?? '',
    phone: hotel.phone ?? ''
  })
  formOpen.value = true
}

function validate(state: HotelInput): FormError[] {
  const errors: FormError[] = []
  if (!state.name?.trim()) errors.push({ name: 'name', message: 'Ad zorunludur' })
  const phone = state.phone?.trim()
  if (phone && !PHONE_RE.test(phone)) {
    errors.push({ name: 'phone', message: 'Geçerli bir telefon girin (7-20 hane; + ( ) - ve boşluk)' })
  }
  return errors
}

async function onSubmit() {
  saving.value = true
  try {
    if (editing.value) {
      await api(`/api/hotels/${editing.value.id}`, { method: 'PUT', body: { ...form } })
      toast.add({ title: 'Otel güncellendi', icon: 'i-lucide-check', color: 'success' })
    } else {
      await api('/api/hotels', { method: 'POST', body: { ...form } })
      toast.add({ title: 'Otel eklendi', icon: 'i-lucide-check', color: 'success' })
    }
    formOpen.value = false
    await refresh()
  } catch (e: unknown) {
    toast.add({ title: 'İşlem başarısız', description: apiError(e), color: 'error' })
  } finally {
    saving.value = false
  }
}

// ---- Delete confirm ----
const deleteOpen = ref(false)
const deleting = ref<Hotel | null>(null)
const deleteLoading = ref(false)

function askDelete(hotel: Hotel) {
  deleting.value = hotel
  deleteOpen.value = true
}

async function confirmDelete() {
  if (!deleting.value) return
  deleteLoading.value = true
  try {
    await api(`/api/hotels/${deleting.value.id}`, { method: 'DELETE' })
    toast.add({ title: 'Otel silindi', icon: 'i-lucide-check', color: 'success' })
    deleteOpen.value = false
    await refresh()
  } catch (e: unknown) {
    toast.add({ title: 'Silinemedi', description: apiError(e), color: 'error' })
  } finally {
    deleteLoading.value = false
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
          Oteller
        </h1>
        <p class="text-muted">
          Otel kayıtlarını yönetin
        </p>
      </div>
      <UButton icon="i-lucide-plus" label="Yeni Otel" @click="openCreate" />
    </div>

    <UTable
      :data="hotels || []"
      :columns="columns"
      :loading="status === 'pending'"
      class="border border-default rounded-lg"
    >
      <template #city-cell="{ row }">
        {{ row.original.city || '—' }}
      </template>
      <template #country-cell="{ row }">
        {{ row.original.country || '—' }}
      </template>
      <template #phone-cell="{ row }">
        {{ row.original.phone || '—' }}
      </template>
      <template #actions-cell="{ row }">
        <div class="flex justify-end gap-1">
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

    <!-- Create / Edit -->
    <UModal v-model:open="formOpen" :title="editing ? 'Otel Düzenle' : 'Yeni Otel'">
      <template #body>
        <UForm id="hotel-form" :state="form" :validate="validate" class="space-y-4" @submit="onSubmit">
          <UFormField label="Ad" name="name" required>
            <UInput v-model="form.name" class="w-full" placeholder="Otel adı" />
          </UFormField>
          <UFormField label="Adres" name="address">
            <UInput v-model="form.address" class="w-full" />
          </UFormField>
          <div class="grid grid-cols-2 gap-4">
            <UFormField label="Şehir" name="city">
              <UInput v-model="form.city" class="w-full" />
            </UFormField>
            <UFormField label="Ülke" name="country">
              <UInput v-model="form.country" class="w-full" />
            </UFormField>
          </div>
          <UFormField label="Telefon" name="phone">
            <UInput
              v-model="form.phone"
              class="w-full"
              inputmode="tel"
              placeholder="+90 212 123 4567"
              @beforeinput="onPhoneBeforeInput"
            />
          </UFormField>
        </UForm>
      </template>
      <template #footer>
        <div class="flex justify-end gap-2 w-full">
          <UButton color="neutral" variant="ghost" label="İptal" @click="formOpen = false" />
          <UButton type="submit" form="hotel-form" :loading="saving" label="Kaydet" />
        </div>
      </template>
    </UModal>

    <!-- Delete confirm -->
    <UModal v-model:open="deleteOpen" title="Oteli sil">
      <template #body>
        <p>
          <strong>{{ deleting?.name }}</strong> otelini silmek istediğinize emin misiniz?
        </p>
        <p class="text-sm text-muted mt-1">
          Bu otele bağlı misafir varsa silme işlemi engellenir.
        </p>
      </template>
      <template #footer>
        <div class="flex justify-end gap-2 w-full">
          <UButton color="neutral" variant="ghost" label="İptal" @click="deleteOpen = false" />
          <UButton color="error" :loading="deleteLoading" label="Sil" @click="confirmDelete" />
        </div>
      </template>
    </UModal>
  </div>
</template>
