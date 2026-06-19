import React from 'react'
import { Button } from './button'

export default {
  title: 'button',
  component: Button,
}

// eslint-disable-next-line react/react-in-jsx-scope
const Template = args => <Button {...args} />

export const Default = Template.bind({})

Default.args = {
  title: 'button',
}
