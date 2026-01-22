type Job = () => Promise<void>

const queue: Job[] = []
let running = 0
const MAX = 4

export function limit(task: Job) {
    return new Promise<void>((resolve, reject) => {
        queue.push(async () => {
            try {
                await task()
                resolve()
            } catch (e) {
                reject(e)
            }
        })
        pump()
    })
}

function pump() {
    if (running >= MAX) return
    const job = queue.shift()
    if (!job) return

    running++
    job().finally(() => {
        running--
        pump()
    })
}
