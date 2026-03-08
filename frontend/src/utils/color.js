// 颜色计算工具函数

// hex 转 rgb
const hexToRgb = (str) => {
  let hexs = ''
  const reg = /^\#?[0-9A-Fa-f]{6}$/
  if (!reg.test(str)) return null
  str = str.replace('#', '')
  hexs = str.match(/../g)
  for (let i = 0; i < 3; i++) hexs[i] = parseInt(hexs[i], 16)
  return hexs
}

// rgb 转 hex
const rgbToHex = (r, g, b) => {
  const hexs = [r.toString(16), g.toString(16), b.toString(16)]
  for (let i = 0; i < 3; i++) {
    if (hexs[i].length === 1) hexs[i] = '0' + hexs[i]
  }
  return '#' + hexs.join('')
}

// 变浅颜色值
export const getLightColor = (color, level) => {
  const rgb = hexToRgb(color)
  if (!rgb) return color
  for (let i = 0; i < 3; i++) {
    rgb[i] = Math.floor((255 - rgb[i]) * level + rgb[i])
  }
  return rgbToHex(rgb[0], rgb[1], rgb[2])
}

// 变深颜色值
export const getDarkColor = (color, level) => {
  const rgb = hexToRgb(color)
  if (!rgb) return color
  for (let i = 0; i < 3; i++) {
    rgb[i] = Math.floor(rgb[i] * (1 - level))
  }
  return rgbToHex(rgb[0], rgb[1], rgb[2])
}
