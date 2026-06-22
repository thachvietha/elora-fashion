export function flyToCart(from: MouseEvent | HTMLElement) {
  const cartEl = document.getElementById('cart-icon-btn')
  if (!cartEl) return

  const toRect = cartEl.getBoundingClientRect()
  const toX = toRect.left + toRect.width / 2
  const toY = toRect.top + toRect.height / 2

  let fromX: number
  let fromY: number
  if (from instanceof MouseEvent) {
    fromX = from.clientX
    fromY = from.clientY
  } else {
    const rect = from.getBoundingClientRect()
    fromX = rect.left + rect.width / 2
    fromY = rect.top + rect.height / 2
  }

  const size = 18
  const ball = document.createElement('div')
  ball.style.cssText = `
    position: fixed;
    width: ${size}px;
    height: ${size}px;
    border-radius: 50%;
    background: radial-gradient(circle at 35% 35%, #d4a96a, #A88148);
    box-shadow: 0 2px 10px rgba(168, 129, 72, 0.55);
    z-index: 99999;
    pointer-events: none;
    left: ${fromX - size / 2}px;
    top: ${fromY - size / 2}px;
  `
  document.body.appendChild(ball)

  const duration = 720
  const start = performance.now()

  function easeInOut(t: number) {
    return t < 0.5 ? 2 * t * t : -1 + (4 - 2 * t) * t
  }

  function step(now: number) {
    const t = Math.min((now - start) / duration, 1)
    const ease = easeInOut(t)

    const arcHeight = Math.min(Math.abs(toY - fromY) * 0.6 + 40, 120)
    const x = fromX + (toX - fromX) * ease
    const y = fromY + (toY - fromY) * ease - arcHeight * Math.sin(Math.PI * t)
    const s = size - (size - 5) * ease
    const opacity = t > 0.75 ? 1 - (t - 0.75) / 0.25 : 1

    ball.style.left = `${x - s / 2}px`
    ball.style.top = `${y - s / 2}px`
    ball.style.width = `${s}px`
    ball.style.height = `${s}px`
    ball.style.opacity = `${opacity}`

    if (t < 1) {
      requestAnimationFrame(step)
    } else {
      ball.remove()
    }
  }

  requestAnimationFrame(step)
}
