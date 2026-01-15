// API Configuration
export const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
export const API_VERSION = 'v1';
export const API_URL = `${API_BASE_URL}/api/${API_VERSION}`;

// App Configuration
export const APP_NAME = 'Looped';
export const APP_DESCRIPTION = 'Kenya\'s Trusted Marketplace for Second-Hand Items';

// Theme Configuration
export const THEME = {
	primary: '#FF5722', // Deep Orange
	primaryDark: '#E64A19',
	primaryLight: '#FF8A65',
	secondary: '#FFC107', // Amber
	success: '#4CAF50',
	error: '#F44336',
	warning: '#FF9800',
	info: '#2196F3',
	background: '#FAFAFA',
	surface: '#FFFFFF',
	text: '#212121',
	textSecondary: '#757575'
};
