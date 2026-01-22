const KEY = 'font_gallery_favorites'

export function loadFavorites(): Set<string> {
    try {
        const arr = JSON.parse(localStorage.getItem(KEY) || '[]')
        return new Set<string>(Array.isArray(arr) ? arr : [])
    } catch {
        return new Set<string>()
    }
}

export function saveFavorites(ids: Set<string>) {
    localStorage.setItem(KEY, JSON.stringify([...ids]))
}

export function toggleFavorite(ids: Set<string>, id: string) {
    const next = new Set(ids)
    if (next.has(id)) next.delete(id)
    else next.add(id)
    saveFavorites(next)
    return next
}
