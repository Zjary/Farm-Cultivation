type AMapPluginName =
  | 'AMap.Scale'
  | 'AMap.ToolBar'
  | 'AMap.MapType'
  | 'AMap.GeometryUtil'
  | 'AMap.Geolocation'
  | 'AMap.PlaceSearch'
  | 'AMap.Geocoder'
  | 'AMap.MouseTool'
  | 'AMap.PolygonEditor'

type AMapGlobal = {
  Map: new (container: string | HTMLElement, options?: Record<string, unknown>) => any
  Marker: new (options?: Record<string, unknown>) => any
  Pixel: new (x: number, y: number) => any
  Scale: new (options?: Record<string, unknown>) => any
  ToolBar: new (options?: Record<string, unknown>) => any
  MapType: new (options?: Record<string, unknown>) => any
  plugin: (plugins: string | string[], callback: () => void) => void
}

declare global {
  interface Window {
    AMap?: AMapGlobal
    _AMapSecurityConfig?: {
      securityJsCode?: string
    }
  }
}

const AMAP_VERSION = '2.0'
const AMAP_SCRIPT_ID = 'farm-cultivation-amap-sdk'
const AMAP_DEFAULT_PLUGINS: AMapPluginName[] = ['AMap.Scale', 'AMap.ToolBar', 'AMap.MapType']

let amapPromise: Promise<AMapGlobal> | null = null

const getAmapConfig = () => {
  const key = import.meta.env.VITE_AMAP_KEY?.trim()
  const securityJsCode = import.meta.env.VITE_AMAP_SECURITY_JS_CODE?.trim()

  if (!key) {
    throw new Error('未配置高德地图 Key，请在 .env.development 中设置 VITE_AMAP_KEY。')
  }

  return { key, securityJsCode }
}

const injectAmapScript = (key: string) => {
  const script = document.createElement('script')
  script.id = AMAP_SCRIPT_ID
  script.type = 'text/javascript'
  script.src = `https://webapi.amap.com/maps?v=${AMAP_VERSION}&key=${key}`
  script.async = true
  document.head.appendChild(script)
  return script
}

export const loadAMap = (plugins: AMapPluginName[] = AMAP_DEFAULT_PLUGINS): Promise<AMapGlobal> => {
  if (window.AMap) {
    return loadAmapPlugins(window.AMap, plugins)
  }

  if (amapPromise) {
    return amapPromise.then((AMap) => loadAmapPlugins(AMap, plugins))
  }

  amapPromise = new Promise<AMapGlobal>((resolve, reject) => {
    try {
      const { key, securityJsCode } = getAmapConfig()

      if (securityJsCode) {
        window._AMapSecurityConfig = { securityJsCode }
      }

      const existingScript = document.getElementById(AMAP_SCRIPT_ID) as HTMLScriptElement | null
      const script = existingScript ?? injectAmapScript(key)

      script.onload = () => {
        if (!window.AMap) {
          reject(new Error('高德地图 SDK 加载成功，但未获取到 AMap 对象。'))
          return
        }

        resolve(window.AMap)
      }

      script.onerror = () => {
        reject(new Error('高德地图 SDK 加载失败，请检查网络、Key 或安全密钥配置。'))
      }
    } catch (error) {
      reject(error)
    }
  })

  return amapPromise.then((AMap) => loadAmapPlugins(AMap, plugins))
}

export const loadAmapPlugins = (
  AMap: AMapGlobal,
  plugins: AMapPluginName[] = AMAP_DEFAULT_PLUGINS
): Promise<AMapGlobal> => {
  if (!plugins.length) {
    return Promise.resolve(AMap)
  }

  return new Promise((resolve) => {
    AMap.plugin(plugins, () => resolve(AMap))
  })
}

export const createAmap = async (
  container: string | HTMLElement,
  options: Record<string, unknown> = {},
  plugins: AMapPluginName[] = AMAP_DEFAULT_PLUGINS
) => {
  const AMap = await loadAMap(plugins)

  return new AMap.Map(container, {
    viewMode: '3D',
    zoom: 15,
    resizeEnable: true,
    ...options
  })
}

