/**
 * Returns a $fetch instance pre-configured with the API base URL.
 *
 * Uses a different base depending on where the code runs:
 *  - Server-side (SSR): the private `apiBase` (inside Docker this is http://backend:8080)
 *  - Client-side (browser): the public `apiBase` (http://localhost:8080)
 *
 * Usage: const api = useApi(); await api('/api/hotels')
 */
export function useApi() {
  const config = useRuntimeConfig()
  const baseURL = import.meta.server
    ? (config.apiBase as string) || (config.public.apiBase as string)
    : (config.public.apiBase as string)
  return $fetch.create({ baseURL })
}
