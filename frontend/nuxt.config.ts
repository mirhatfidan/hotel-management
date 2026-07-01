// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  modules: [
    '@nuxt/eslint',
    '@nuxt/ui'
  ],

  devtools: {
    enabled: true
  },

  css: ['~/assets/css/main.css'],

  runtimeConfig: {
    // Server-side (SSR) API base. Override with NUXT_API_BASE (Docker: http://backend:8080).
    apiBase: 'http://localhost:8080',
    public: {
      // Client-side (browser) API base. Override with NUXT_PUBLIC_API_BASE.
      apiBase: 'http://localhost:8080'
    }
  },

  compatibilityDate: '2025-01-15',

  eslint: {
    config: {
      stylistic: {
        commaDangle: 'never',
        braceStyle: '1tbs'
      }
    }
  }
})
