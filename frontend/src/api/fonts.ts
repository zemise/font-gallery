export type FontItem = {
    id: string
    fileName: string
    family: string
    subfamily?: string | null
    fullName?: string | null
    format: string
    sizeBytes: number
    lastModified: number
    url: string // /fonts/{id}
}

export type Paged<T> = {
    total: number
    page: number
    size: number
    items: T[]
}

export async function fetchFonts(params: { page: number; size: number; q?: string }) {
    const usp = new URLSearchParams()
    usp.set('page', String(params.page))
    usp.set('size', String(params.size))
    if (params.q) usp.set('q', params.q)

    const res = await fetch(`/api/fonts?${usp.toString()}`)
    if (!res.ok) throw new Error(`fetchFonts failed: ${res.status}`)
    return (await res.json()) as Paged<FontItem>
}
