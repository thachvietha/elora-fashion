import type { FormItemRule } from 'naive-ui'

const ATTRIBUTE_NAME_REGEX = /^[\p{L}\p{N}][\p{L}\p{N}\s&.,:'’()/%+#°®™-]*$/u
const HAS_LETTER_REGEX = /\p{L}/u

export function normalizeProductName(value: string): string {
  return (value || '').normalize('NFC').trim().replace(/\s+/g, ' ')
}

export function createAttributeNameRules(
  fieldLabel: string,
  minLength = 2,
  maxLength = 100,
  allowNumericOnly = false,
): FormItemRule[] {
  return [
    {
      required: true,
      trigger: ['blur', 'input'],
      validator: (_rule, rawValue: string) => {
        const value = rawValue || ''
        const normalized = normalizeProductName(value)
        if (!normalized) {
          return new Error(`Vui lòng nhập ${fieldLabel.toLowerCase()}`)
        }
        if (value !== value.trim().replace(/\s+/g, ' ')) {
          return new Error(`${fieldLabel} không được có khoảng trắng đầu, cuối hoặc nhiều khoảng trắng liên tiếp`)
        }
        if (normalized.length < minLength || normalized.length > maxLength) {
          return new Error(`${fieldLabel} phải từ ${minLength} đến ${maxLength} ký tự`)
        }
        if (!ATTRIBUTE_NAME_REGEX.test(normalized)) {
          return new Error(`${fieldLabel} chứa ký tự không hợp lệ`)
        }
        if (!allowNumericOnly && !HAS_LETTER_REGEX.test(normalized)) {
          return new Error(`${fieldLabel} phải chứa ít nhất một chữ cái`)
        }
        return true
      },
    },
  ]
}

export function createProductNameRules(): FormItemRule[] {
  return createAttributeNameRules('Tên sản phẩm', 2, 200)
}

export const HEX_COLOR_RULES: FormItemRule[] = [
  {
    required: true,
    message: 'Vui lòng chọn mã màu',
    trigger: ['blur', 'input'],
  },
  {
    validator: (_rule, value: string) => /^#[0-9A-F]{6}$/i.test(value || ''),
    message: 'Mã màu hex phải có dạng #RRGGBB',
    trigger: ['blur', 'input'],
  },
]
