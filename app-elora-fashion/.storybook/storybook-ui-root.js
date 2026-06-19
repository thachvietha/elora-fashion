import React from 'react';

import {StorybookUI} from 'react-native-device-preview';
import {getStories} from './storybook.requires';

export const StorybookRootUI = () => <StorybookUI stories={getStories()} />;
