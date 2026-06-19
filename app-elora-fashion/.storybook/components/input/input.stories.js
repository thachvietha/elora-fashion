import React from 'react'
import { Input } from './input'

export default {
  title: 'input',
  component: Input,
}

const Template = args => <Input {...args} />

export const Default = Template.bind({})

Default.args = {
  style: { borderRadius: 8, borderBottomColor: 'black', borderWidth: 1 },
}
