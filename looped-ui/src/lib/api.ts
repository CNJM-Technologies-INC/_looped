import { API_URL } from './config';
import { goto } from '$app/navigation';
import { browser } from '$app/environment';

// Token management
export const getToken = (): string | null => {
	if (!browser) return null;
	return localStorage.getItem('accessToken');
};

export const getRefreshToken = (): string | null => {
	if (!browser) return null;
	return localStorage.getItem('refreshToken');
};

export const setTokens = (accessToken: string, refreshToken: string) => {
	if (!browser) return;
	localStorage.setItem('accessToken', accessToken);
	localStorage.setItem('refreshToken', refreshToken);
};

export const clearTokens = () => {
	if (!browser) return;
	localStorage.removeItem('accessToken');
	localStorage.removeItem('refreshToken');
	localStorage.removeItem('user');
};

export const getUser = () => {
	if (!browser) return null;
	const user = localStorage.getItem('user');
	return user ? JSON.parse(user) : null;
};

export const setUser = (user: any) => {
	if (!browser) return;
	localStorage.setItem('user', JSON.stringify(user));
};

// API Client
class ApiClient {
	private async request(endpoint: string, options: RequestInit = {}) {
		const url = `${API_URL}${endpoint}`;
		const token = getToken();

		const headers: HeadersInit = {
			'Content-Type': 'application/json',
			...options.headers
		};

		if (token) {
			headers['Authorization'] = `Bearer ${token}`;
		}

		try {
			const response = await fetch(url, {
				...options,
				headers
			});

			// Handle 401 - try to refresh token
			if (response.status === 401 && token) {
				const refreshed = await this.refreshToken();
				if (refreshed) {
					// Retry request with new token
					headers['Authorization'] = `Bearer ${getToken()}`;
					const retryResponse = await fetch(url, { ...options, headers });
					return await retryResponse.json();
				} else {
					clearTokens();
					goto('/login');
					throw new Error('Session expired');
				}
			}

			return await response.json();
		} catch (error) {
			console.error('API Error:', error);
			throw error;
		}
	}

	async get(endpoint: string) {
		return this.request(endpoint, { method: 'GET' });
	}

	async post(endpoint: string, data: any) {
		return this.request(endpoint, {
			method: 'POST',
			body: JSON.stringify(data)
		});
	}

	async put(endpoint: string, data: any) {
		return this.request(endpoint, {
			method: 'PUT',
			body: JSON.stringify(data)
		});
	}

	async delete(endpoint: string) {
		return this.request(endpoint, { method: 'DELETE' });
	}

	// Auth endpoints
	async register(data: any) {
		return this.post('/auth/register', data);
	}

	async login(email: string, password: string) {
		const response = await this.post('/auth/login', { email, password });
		if (response.success) {
			setTokens(response.accessToken, response.refreshToken);
			setUser(response.user);
		}
		return response;
	}

	async logout() {
		const refreshToken = getRefreshToken();
		if (refreshToken) {
			await this.post('/auth/logout', { refreshToken });
		}
		clearTokens();
		goto('/login');
	}

	async refreshToken() {
		const refreshToken = getRefreshToken();
		if (!refreshToken) return false;

		try {
			const response = await fetch(`${API_URL}/auth/refresh`, {
				method: 'POST',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify({ refreshToken })
			});

			const data = await response.json();
			if (data.success) {
				localStorage.setItem('accessToken', data.accessToken);
				return true;
			}
			return false;
		} catch {
			return false;
		}
	}

	async verifyEmail(token: string) {
		return this.post('/auth/verify-email', { token });
	}

	// Items endpoints
	async getItems(page = 1, pageSize = 20) {
		return this.get(`/items?page=${page}&pageSize=${pageSize}`);
	}

	async getItem(id: number) {
		return this.get(`/items/${id}`);
	}

	async searchItems(query: string, page = 1, pageSize = 20) {
		return this.get(`/items/search?q=${encodeURIComponent(query)}&page=${page}&pageSize=${pageSize}`);
	}

	async getItemsByCategory(categoryId: number, page = 1, pageSize = 20) {
		return this.get(`/items/category/${categoryId}?page=${page}&pageSize=${pageSize}`);
	}

	async getMyItems(page = 1, pageSize = 20) {
		return this.get(`/items/my?page=${page}&pageSize=${pageSize}`);
	}

	async createItem(data: any) {
		return this.post('/items', data);
	}

	async updateItem(id: number, data: any) {
		return this.put(`/items/${id}`, data);
	}

	async deleteItem(id: number) {
		return this.delete(`/items/${id}`);
	}

	// Categories endpoints
	async getCategories() {
		return this.get('/categories');
	}

	async getRootCategories() {
		return this.get('/categories/root');
	}

	// Sales endpoints
	async checkout(itemId: number) {
		return this.post('/sales/checkout', { itemId });
	}

	async getSale(id: number) {
		return this.get(`/sales/${id}`);
	}

	async markShipped(id: number) {
		return this.post(`/sales/${id}/ship`, {});
	}

	async confirmDelivery(id: number) {
		return this.post(`/sales/${id}/confirm-delivery`, {});
	}

	async getPurchases(page = 1, pageSize = 20) {
		return this.get(`/sales/purchases?page=${page}&pageSize=${pageSize}`);
	}

	async getSales(page = 1, pageSize = 20) {
		return this.get(`/sales/sales?page=${page}&pageSize=${pageSize}`);
	}

	// Disputes endpoints
	async raiseDispute(saleId: number, reason: string, description: string) {
		return this.post('/disputes', { saleId, reason, description });
	}

	async getMyDisputes(page = 1, pageSize = 20) {
		return this.get(`/disputes/my?page=${page}&pageSize=${pageSize}`);
	}
}

export const api = new ApiClient();
