<script setup lang="ts">
useHead({
  htmlAttrs: { lang: 'tr' },
  link: [{ rel: 'icon', href: '/favicon.ico' }]
})

useSeoMeta({
  title: 'Otel Yönetimi',
  description: 'Acente otel ve misafir yönetim sistemi'
})

const links = [
  { label: 'Genel Bakış', icon: 'i-lucide-layout-dashboard', to: '/' },
  { label: 'Oteller', icon: 'i-lucide-building-2', to: '/hotels' },
  { label: 'Misafirler', icon: 'i-lucide-users', to: '/guests' }
]
</script>

<template>
  <UApp>
    <UHeader>
      <template #left>
        <NuxtLink to="/" class="flex items-center gap-2 font-bold text-lg">
          <span>🏨</span>
          <span>Otel Yönetimi</span>
        </NuxtLink>
      </template>

      <UNavigationMenu :items="links" />

      <template #right>
        <UColorModeButton />
      </template>
    </UHeader>

    <UMain>
      <UContainer class="py-8">
        <NuxtPage />
      </UContainer>
    </UMain>
  </UApp>
</template>
