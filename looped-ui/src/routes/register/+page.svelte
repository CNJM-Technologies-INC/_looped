<script lang="ts">
	import { api } from '$lib/api';
	import { goto } from '$app/navigation';
	import { APP_NAME } from '$lib/config';

	let formData = {
		firstName: '',
		lastName: '',
		email: '',
		phoneNumber: '',
		password: '',
		confirmPassword: ''
	};
	let error = '';
	let loading = false;
	let success = false;

	async function handleRegister() {
		if (
			!formData.firstName ||
			!formData.lastName ||
			!formData.email ||
			!formData.phoneNumber ||
			!formData.password
		) {
			error = 'Please fill in all fields';
			return;
		}

		if (formData.password !== formData.confirmPassword) {
			error = 'Passwords do not match';
			return;
		}

		if (formData.password.length < 8) {
			error = 'Password must be at least 8 characters';
			return;
		}

		loading = true;
		error = '';

		try {
			const response = await api.register({
				firstName: formData.firstName,
				lastName: formData.lastName,
				email: formData.email,
				phoneNumber: formData.phoneNumber,
				password: formData.password
			});

			if (response.success) {
				success = true;
				setTimeout(() => goto('/login'), 3000);
			} else {
				error = response.message || 'Registration failed';
			}
		} catch (err) {
			error = 'An error occurred. Please try again.';
		} finally {
			loading = false;
		}
	}
</script>

<div class="min-h-[calc(100vh-16rem)] flex items-center justify-center px-4 py-8">
	<div class="max-w-md w-full">
		<div class="text-center mb-8">
			<h2 class="text-3xl font-bold text-gray-900">Create your account</h2>
			<p class="mt-2 text-sm text-gray-600">
				Join {APP_NAME} and start buying or selling today
			</p>
		</div>

		<div class="card p-8">
			{#if success}
				<div class="bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded">
					<p class="font-medium">Registration successful!</p>
					<p class="text-sm mt-1">Please check your email to verify your account. Redirecting to login...</p>
				</div>
			{:else}
				<form on:submit|preventDefault={handleRegister} class="space-y-6">
					{#if error}
						<div class="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
							{error}
						</div>
					{/if}

					<div class="grid grid-cols-2 gap-4">
						<div>
							<label for="firstName" class="label">First name</label>
							<input
								id="firstName"
								type="text"
								bind:value={formData.firstName}
								required
								class="input"
								placeholder="John"
							/>
						</div>

						<div>
							<label for="lastName" class="label">Last name</label>
							<input
								id="lastName"
								type="text"
								bind:value={formData.lastName}
								required
								class="input"
								placeholder="Doe"
							/>
						</div>
					</div>

					<div>
						<label for="email" class="label">Email address</label>
						<input
							id="email"
							type="email"
							bind:value={formData.email}
							required
							class="input"
							placeholder="you@example.com"
						/>
					</div>

					<div>
						<label for="phoneNumber" class="label">Phone number</label>
						<input
							id="phoneNumber"
							type="tel"
							bind:value={formData.phoneNumber}
							required
							class="input"
							placeholder="+254712345678"
						/>
					</div>

					<div>
						<label for="password" class="label">Password</label>
						<input
							id="password"
							type="password"
							bind:value={formData.password}
							required
							class="input"
							placeholder="At least 8 characters"
						/>
					</div>

					<div>
						<label for="confirmPassword" class="label">Confirm password</label>
						<input
							id="confirmPassword"
							type="password"
							bind:value={formData.confirmPassword}
							required
							class="input"
							placeholder="Re-enter your password"
						/>
					</div>

					<button type="submit" disabled={loading} class="btn-primary w-full">
						{loading ? 'Creating account...' : 'Create account'}
					</button>
				</form>

				<div class="mt-6 text-center">
					<p class="text-sm text-gray-600">
						Already have an account?
						<a href="/login" class="font-medium text-primary hover:text-primary-dark">
							Sign in
						</a>
					</p>
				</div>
			{/if}
		</div>
	</div>
</div>
