const loadedKeys = new Set<string>()

export async function ensureFontLoaded(key: string, family: string, url: string) {
    if (loadedKeys.has(key)) return

    const face = new FontFace(family, `url(${url})`)
    await face.load()
    document.fonts.add(face)

    loadedKeys.add(key)
}
