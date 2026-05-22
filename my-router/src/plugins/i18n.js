import { createI18n } from 'vue-i18n'
import zh from '../locales/zh.js'

const messages = {
  zh
}

const i18n = createI18n({
  legacy: false, // 使用Composition API模式
  locale: 'zh', // 默认语言
  fallbackLocale: 'zh', // 回退语言
  messages // 语言包
})

export default i18n