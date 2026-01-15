<script lang="ts">
	import { onMount } from 'svelte';
	import { page } from '$app/stores';
	import { goto } from '$app/navigation';
	import { api, getUser, clearTokens } from '$lib/api';
	import { APP_NAME } from '$lib/config';
	import '../app.css';

	let user: any = null;
	let mobileMenuOpen = false;

	onMount(() => {
		user = getUser();
	});

	async function handleLogout() {
		await api.logout();
		user = null;
		goto('/login');
	}

	function toggleMobileMenu() {
		mobileMenuOpen = !mobileMenuOpen;
	}
</script>

<div class="min-h-screen bg-gray-50">
	<!-- Navigation -->
	<nav class="bg-white shadow-sm border-b border-gray-200">
		<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
			<div class="flex justify-between h-16">
				<div class="flex">
					<!-- Logo -->
					<a href="/" class="flex items-center">
						<span class="text-2xl font-bold text-primary">{APP_NAME}</span>
					</a>

					<!-- Desktop Navigation -->
					<div class="hidden sm:ml-8 sm:flex sm:space-x-8">
						<a
							href="/"
							class="inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium {$page.url
								.pathname === '/'
								? 'border-primary text-gray-900'
								: 'border-transparent text-gray-500 hover:border-gray-300 hover:text-gray-700'}"
						>
							Browse
						</a>
						{#if user}
							<a
								href="/my-items"
								class="inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium {$page.url
									.pathname === '/my-items'
									? 'border-primary text-gray-900'
									: 'border-transparent text-gray-500 hover:border-gray-300 hover:text-gray-700'}"
							>
								My Items
							</a>
							<a
								href="/purchases"
								class="inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium {$page.url
									.pathname === '/purchases'
									? 'border-primary text-gray-900'
									: 'border-transparent text-gray-500 hover:border-gray-300 hover:text-gray-700'}"
							>
								Purchases
							</a>
							<a
								href="/sales"
								class="inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium {$page.url
									.pathname === '/sales'
									? 'border-primary text-gray-900'
									: 'border-transparent text-gray-500 hover:border-gray-300 hover:text-gray-700'}"
							>
								Sales
							</a>
						{/if}
					</div>
				</div>

				<!-- Right side -->
				<div class="hidden sm:ml-6 sm:flex sm:items-center sm:space-x-4">
					{#if user}
						<a
							href="/items/new"
							class="btn-primary"
						>
							Sell Item
						</a>
						<div class="relative">
							<button
								class="flex items-center text-sm font-medium text-gray-700 hover:text-gray-900"
							>
								<span>{user.firstName} {user.lastName}</span>
							</button>
						</div>
						<button on:click={handleLogout} class="text-sm text-gray-500 hover:text-gray-700">
							Logout
						</button>
					{:else}
						<a href="/login" class="text-sm font-medium text-gray-700 hover:text-gray-900">
							Login
						</a>
						<a href="/register" class="btn-primary"> Sign Up </a>
					{/if}
				</div>

				<!-- Mobile menu button -->
				<div class="flex items-center sm:hidden">
					<button
						on:click={toggleMobileMenu}
						class="inline-flex items-center justify-center p-2 rounded-md text-gray-400 hover:text-gray-500 hover:bg-gray-100"
					>
						<svg
							class="h-6 w-6"
							fill="none"
							viewBox="0 0 24 24"
							stroke="currentColor"
						>
							{#if mobileMenuOpen}
								<path
									stroke-linecap="round"
									stroke-linejoin="round"
									stroke-width="2"
									d="M6 18L18 6M6 6l12 12"
								/>
							{:else}
								<path
									stroke-linecap="round"
									stroke-linejoin="round"
									stroke-width="2"
									d="M4 6h16M4 12h16M4 18h16"
								/>
							{/if}
						</svg>
					</button>
				</div>
			</div>
		</div>

		<!-- Mobile menu -->
		{#if mobileMenuOpen}
			<div class="sm:hidden border-t border-gray-200">
				<div class="pt-2 pb-3 space-y-1">
					<a
						href="/"
						class="block pl-3 pr-4 py-2 border-l-4 text-base font-medium {$page.url.pathname ===
						'/'
							? 'border-primary bg-orange-50 text-primary'
							: 'border-transparent text-gray-500 hover:bg-gray-50 hover:border-gray-300 hover:text-gray-700'}"
					>
						Browse
					</a>
					{#if user}
						<a
							href="/my-items"
							class="block pl-3 pr-4 py-2 border-l-4 text-base font-medium {$page.url
								.pathname === '/my-items'
								? 'border-primary bg-orange-50 text-primary'
								: 'border-transparent text-gray-500 hover:bg-gray-50 hover:border-gray-300 hover:text-gray-700'}"
						>
							My Items
						</a>
						<a
							href="/purchases"
							class="block pl-3 pr-4 py-2 border-l-4 text-base font-medium {$page.url
								.pathname === '/purchases'
								? 'border-primary bg-orange-50 text-primary'
								: 'border-transparent text-gray-500 hover:bg-gray-50 hover:border-gray-300 hover:text-gray-700'}"
						>
							Purchases
						</a>
						<a
							href="/sales"
							class="block pl-3 pr-4 py-2 border-l-4 text-base font-medium {$page.url
								.pathname === '/sales'
								? 'border-primary bg-orange-50 text-primary'
								: 'border-transparent text-gray-500 hover:bg-gray-50 hover:border-gray-300 hover:text-gray-700'}"
						>
							Sales
						</a>
						<a
							href="/items/new"
							class="block pl-3 pr-4 py-2 border-l-4 border-transparent text-base font-medium text-gray-500 hover:bg-gray-50 hover:border-gray-300 hover:text-gray-700"
						>
							Sell Item
						</a>
						<button
							on:click={handleLogout}
							class="block w-full text-left pl-3 pr-4 py-2 border-l-4 border-transparent text-base font-medium text-gray-500 hover:bg-gray-50 hover:border-gray-300 hover:text-gray-700"
						>
							Logout
						</button>
					{:else}
						<a
							href="/login"
							class="block pl-3 pr-4 py-2 border-l-4 border-transparent text-base font-medium text-gray-500 hover:bg-gray-50 hover:border-gray-300 hover:text-gray-700"
						>
							Login
						</a>
						<a
							href="/register"
							class="block pl-3 pr-4 py-2 border-l-4 border-transparent text-base font-medium text-gray-500 hover:bg-gray-50 hover:border-gray-300 hover:text-gray-700"
						>
							Sign Up
						</a>
					{/if}
				</div>
			</div>
		{/if}
	</nav>

	<!-- Main Content -->
	<main>
		<slot />
	</main>

	<!-- Footer -->
	<footer class="bg-white border-t border-gray-200 mt-12">
		<div class="max-w-7xl mx-auto py-8 px-4 sm:px-6 lg:px-8">
			<div class="text-center text-gray-500 text-sm">
				<p>&copy; 2025 {APP_NAME}. All rights reserved.</p>
				<p class="mt-2">Kenya's Trusted Marketplace for Second-Hand Items</p>
			</div>
		</div>
	</footer>
</div>
