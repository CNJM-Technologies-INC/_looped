<script lang="ts">
	import { api, setUser } from '$lib/api';
	import { goto } from '$app/navigation';
	import { APP_NAME } from '$lib/config';

	let email = '';
	let password = '';
	let error = '';
	let loading = false;

	async function handleLogin() {
		if (!email || !password) {
			error = 'Please fill in all fields';
			return;
		}

		loading = true;
		error = '';

		try {
			const response = await api.login(email, password);
			if (response.success) {
				goto('/');
			} else {
				error = response.message || 'Login failed';
			}
		} catch (err) {
			error = 'An error occurred. Please try again.';
		} finally {
			loading = false;
		}
	}
</script>

<div class="min-h-[calc(100vh-16rem)] flex items-center justify-center px-4">
	<div class="max-w-md w-full">
		<div class="text-center mb-8">
			<h2 class="text-3xl font-bold text-gray-900">Welcome back</h2>
			<p class="mt-2 text-sm text-gray-600">
				Sign in to your {APP_NAME} account
			</p>
		</div>

		<div class="card p-8">
			<form on:submit|preventDefault={handleLogin} class="space-y-6">
				{#if error}
					<div class="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
						{error}
					</div>
				{/if}

				<div>
					<label for="email" class="label">Email address</label>
					<input
						id="email"
						type="email"
						bind:value={email}
						required
						class="input"
						placeholder="you@example.com"
					/>
				</div>

				<div>
					<label for="password" class="label">Password</label>
					<input
						id="password"
						type="password"
						bind:value={password}
						required
						class="input"
						placeholder="Enter your password"
					/>
				</div>

				<button type="submit" disabled={loading} class="btn-primary w-full">
					{loading ? 'Signing in...' : 'Sign in'}
				</button>
			</form>

			<div class="mt-6 text-center">
				<p class="text-sm text-gray-600">
					Don't have an account?
					<a href="/register" class="font-medium text-primary hover:text-primary-dark">
						Sign up
					</a>
				</p>
			</div>
		</div>
	</div>
</div>
