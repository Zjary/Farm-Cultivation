export type BoundaryPoint = {
  lng: number
  lat: number
}

export type PlotMapItem = {
  plotId?: number
  plotNo: string
  location: string
  area: number
  soilType: string
  fertilityLevel: string
  status: string
  remark: string
  remarkText: string
  boundaryPoints: BoundaryPoint[]
  centerLng?: number
  centerLat?: number
  fillColor: string
  strokeColor: string
  fillOpacity: number
  strokeOpacity: number
  strokeWeight: number
}

export const PLOT_META_MARKER = '__PLOT_MAP_META__='
export const DEFAULT_MAP_CENTER: [number, number] = [126.553, 43.843]

const normalizeNumber = (value: unknown) => {
  const num = Number(value)
  return Number.isFinite(num) ? num : undefined
}

export const parseBoundaryPoints = (value: unknown): BoundaryPoint[] => {
  try {
    const source = typeof value === 'string' ? JSON.parse(value) : value
    if (!Array.isArray(source)) {
      return []
    }

    return source
      .map((item: any) => ({
        lng: Number(item.lng ?? item[0]),
        lat: Number(item.lat ?? item[1])
      }))
      .filter((item) => Number.isFinite(item.lng) && Number.isFinite(item.lat))
  } catch {
    return []
  }
}

export const getStatusStyle = (status?: string) => {
  if (status === '1') return { fillColor: '#E6A23C', strokeColor: '#B87916' }
  if (status === '2') return { fillColor: '#909399', strokeColor: '#606266' }
  return { fillColor: '#67C23A', strokeColor: '#3B8B1E' }
}

export const extractPlotMetaFromRemark = (remark?: string) => {
  if (!remark) {
    return {
      remarkText: '',
      boundaryPoints: [] as BoundaryPoint[],
      centerLng: undefined as number | undefined,
      centerLat: undefined as number | undefined,
      fillColor: undefined as string | undefined,
      strokeColor: undefined as string | undefined,
      fillOpacity: undefined as number | undefined,
      strokeOpacity: undefined as number | undefined,
      strokeWeight: undefined as number | undefined
    }
  }

  const markerIndex = remark.indexOf(PLOT_META_MARKER)
  if (markerIndex === -1) {
    return {
      remarkText: remark,
      boundaryPoints: [] as BoundaryPoint[],
      centerLng: undefined,
      centerLat: undefined,
      fillColor: undefined,
      strokeColor: undefined,
      fillOpacity: undefined,
      strokeOpacity: undefined,
      strokeWeight: undefined
    }
  }

  const remarkText = remark.slice(0, markerIndex).trim()
  const jsonText = remark.slice(markerIndex + PLOT_META_MARKER.length).trim()

  try {
    const meta = JSON.parse(jsonText)
    return {
      remarkText,
      boundaryPoints: parseBoundaryPoints(meta.boundaryPoints),
      centerLng: Number(meta.centerLng) || undefined,
      centerLat: Number(meta.centerLat) || undefined,
      fillColor: meta.fillColor,
      strokeColor: meta.strokeColor,
      fillOpacity: Number(meta.fillOpacity),
      strokeOpacity: Number(meta.strokeOpacity),
      strokeWeight: Number(meta.strokeWeight)
    }
  } catch {
    return {
      remarkText: remark,
      boundaryPoints: [] as BoundaryPoint[],
      centerLng: undefined,
      centerLat: undefined,
      fillColor: undefined,
      strokeColor: undefined,
      fillOpacity: undefined,
      strokeOpacity: undefined,
      strokeWeight: undefined
    }
  }
}

export const buildPlotRemark = (remarkText: string, _plot: PlotMapItem) => {
  const cleanRemark = remarkText?.trim() || ''
  return cleanRemark
}

export const normalizePlotItem = (row: any): PlotMapItem => {
  const styles = getStatusStyle(row.status)
  const meta = extractPlotMetaFromRemark(row.remark)
  const directBoundaryPoints = parseBoundaryPoints(row.boundaryPoints)

  return {
    plotId: row.plotId,
    plotNo: row.plotNo || '',
    location: row.location || '',
    area: Number(row.area) || 0,
    soilType: row.soilType || '',
    fertilityLevel: row.fertilityLevel || '',
    status: row.status || '0',
    remark: row.remark || '',
    remarkText: meta.remarkText || '',
    boundaryPoints: directBoundaryPoints.length ? directBoundaryPoints : meta.boundaryPoints,
    centerLng: normalizeNumber(row.centerLng) ?? meta.centerLng,
    centerLat: normalizeNumber(row.centerLat) ?? meta.centerLat,
    fillColor: row.fillColor || meta.fillColor || styles.fillColor,
    strokeColor: row.strokeColor || meta.strokeColor || styles.strokeColor,
    fillOpacity: normalizeNumber(row.fillOpacity) ?? (typeof meta.fillOpacity === 'number' && Number.isFinite(meta.fillOpacity) ? meta.fillOpacity : 0.45),
    strokeOpacity: normalizeNumber(row.strokeOpacity) ?? (typeof meta.strokeOpacity === 'number' && Number.isFinite(meta.strokeOpacity) ? meta.strokeOpacity : 0.9),
    strokeWeight: normalizeNumber(row.strokeWeight) ?? (typeof meta.strokeWeight === 'number' && Number.isFinite(meta.strokeWeight) ? meta.strokeWeight : 2)
  }
}

export const getStatusLabel = (status?: string) => (status === '1' ? '种植中' : status === '2' ? '休耕' : '空闲')
export const getStatusTagType = (status?: string) => (status === '1' ? 'warning' : status === '2' ? 'info' : 'success')
export const formatArea = (area?: number) => Number(area || 0).toFixed(2)
export const formatCoordinate = (value?: number) => (Number.isFinite(value) ? Number(value).toFixed(6) : '--')
export const getPolygonPath = (points: BoundaryPoint[]) => points.map((item) => [item.lng, item.lat])
