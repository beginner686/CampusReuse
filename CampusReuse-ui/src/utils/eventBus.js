// 自定义事件总线 - 不依赖外部库
class EventBus {
    constructor() {
        this.events = {}
    }

    on(event, callback) {
        if (!this.events[event]) {
            this.events[event] = []
        }
        this.events[event].push(callback)
    }

    off(event, callback) {
        if (!this.events[event]) return
        if (callback) {
            this.events[event] = this.events[event].filter(cb => cb !== callback)
        } else {
            delete this.events[event]
        }
    }

    emit(event, ...args) {
        if (!this.events[event]) return
        this.events[event].forEach(callback => callback(...args))
    }
}

const eventBus = new EventBus()

export default eventBus
