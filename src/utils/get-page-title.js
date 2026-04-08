import defaultSettings from '@/settings'

const title = defaultSettings.title || '个人康复管理系统'

export default function getPageTitle(pageTitle) {
  if (pageTitle) {
    return `${pageTitle} - ${title}`
  }
  return `${title}`
}
