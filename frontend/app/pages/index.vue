<script setup lang="ts">
const api = useApi()

const { data: hotels, error: hotelsError, status: hotelsStatus } = await useAsyncData(
  'dashboard-hotels',
  () => api<unknown[]>('/api/hotels')
)

const { data: guests, error: guestsError, status: guestsStatus } = await useAsyncData(
  'dashboard-guests',
  () => api<{ totalElements: number }>('/api/guests')
)

const backendOk = computed(() => !hotelsError.value && !guestsError.value)
</script>

<template>
  <div class="space-y-6">
    <div>
      <h1 class="text-2xl font-bold">
        Genel Bakış
      </h1>
      <p class="text-muted">
        Acente otel ve misafir yönetim sistemi
      </p>
    </div>

    <UAlert
      v-if="!backendOk"
      color="error"
      variant="subtle"
      icon="i-lucide-server-off"
      title="Backend'e bağlanılamadı"
      :description="`API adresi: ${useRuntimeConfig().public.apiBase}`"
    />
    <UAlert
      v-else
      color="success"
      variant="subtle"
      icon="i-lucide-server"
      title="Backend bağlantısı başarılı"
      description="API çalışıyor ve erişilebilir."
    />

    <div class="grid gap-4 sm:grid-cols-2">
      <UCard>
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-muted">
              Toplam Otel
            </p>
            <p class="text-3xl font-bold">
              {{ hotelsStatus === 'pending' ? '…' : (hotels?.length ?? 0) }}
            </p>
          </div>
          <UIcon name="i-lucide-building-2" class="size-10 text-primary" />
        </div>
        <template #footer>
          <UButton to="/hotels" variant="link" trailing-icon="i-lucide-arrow-right" :padded="false">
            Otelleri yönet
          </UButton>
        </template>
      </UCard>

      <UCard>
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-muted">
              Toplam Misafir
            </p>
            <p class="text-3xl font-bold">
              {{ guestsStatus === 'pending' ? '…' : (guests?.totalElements ?? 0) }}
            </p>
          </div>
          <UIcon name="i-lucide-users" class="size-10 text-primary" />
        </div>
        <template #footer>
          <UButton to="/guests" variant="link" trailing-icon="i-lucide-arrow-right" :padded="false">
            Misafirleri yönet
          </UButton>
        </template>
      </UCard>
    </div>
  </div>
</template>
