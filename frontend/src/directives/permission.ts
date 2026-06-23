import { useUserStore } from '@/stores/user'

export const permission = {
  mounted(el: HTMLElement, binding: { value: string }) {
    const userStore = useUserStore()
    if (!userStore.hasPermission(binding.value)) {
      el.parentNode?.removeChild(el)
    }
  }
}
