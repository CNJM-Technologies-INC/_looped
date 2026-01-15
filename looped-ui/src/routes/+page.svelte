<script lang="ts">
	import { onMount } from 'svelte';
	import { api } from '$lib/api';
	import { goto } from '$app/navigation';

	let items: any[] = [];
	let categories: any[] = [];
	let loading = true;
	let searchQuery = '';
	let selectedCategory: number | null = null;
	let currentPage = 1;
	let totalPages = 1;

	onMount(async () => {
		await loadCategories();
		await loadItems();
	});

	async function loadCategories() {
		try {
			const response = await api.getRootCategories();
			if (response.success) {
				categories = response.categories;
			}
		} catch (error) {
			console.error('Failed to load categories:', error);
		}
	}

	async function loadItems() {
		loading = true;
		try {
			let response;
			if (searchQuery) {
				response = await api.searchItems(searchQuery, currentPage);
			} else if (selectedCategory) {
				response = await api.getItemsByCategory(selectedCategory, currentPage);
			} else {
				response = await api.getItems(currentPage);
			}

			if (response.success) {
				items = response.items;
				totalPages = response.totalPages || 1;
			}
		} catch (error) {
			console.error('Failed to load items:', error);
		} finally {
			loading = false;
		}
	}

	function handleSearch() {
		currentPage = 1;
		loadItems();
	}

	function selectCategory(categoryId: number | null) {
		selectedCategory = categoryId;
		currentPage = 1;
		loadItems();
	}

	function viewItem(itemId: number) {
		goto(`/items/${itemId}`);
	}

	function nextPage() {
		if (currentPage < totalPages) {
			currentPage++;
			loadItems();
		}
	}

	function prevPage() {
		if (currentPage > 1) {
			currentPage--;
			loadItems();
		}
	}

	function formatPrice(price: number): string {
		return new Intl.NumberFormat('en-KE', {
			style: 'currency',
			currency: 'KES'
		}).format(price);
	}
</script>

<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
	<!-- Hero Section -->
	<div class="text-center mb-12">
		<h1 class="text-4xl font-bold text-gray-900 mb-4">
			Kenya's Trusted Marketplace for Second-Hand Items
		</h1>
		<p class="text-lg text-gray-600 mb-8">
			Buy and sell quality pre-owned items with confidence
		</p>

		<!-- Search Bar -->
		<div class="max-w-2xl mx-auto">
			<div class="flex gap-2">
				<input
					type="text"
					bind:value={searchQuery}
					on:keypress={(e) => e.key === 'Enter' && handleSearch()}
					placeholder="Search for items..."
					class="input flex-1"
				/>
				<button on:click={handleSearch} class="btn-primary">Search</button>
			</div>
		</div>
	</div>

	<!-- Categories -->
	<div class="mb-8">
		<h2 class="text-xl font-semibold text-gray-900 mb-4">Categories</h2>
		<div class="flex flex-wrap gap-2">
			<button
				on:click={() => selectCategory(null)}
				class="px-4 py-2 rounded-full text-sm font-medium transition-colors {selectedCategory ===
				null
					? 'bg-primary text-white'
					: 'bg-gray-100 text-gray-700 hover:bg-gray-200'}"
			>
				All Items
			</button>
			{#each categories as category}
				<button
					on:click={() => selectCategory(category.id)}
					class="px-4 py-2 rounded-full text-sm font-medium transition-colors {selectedCategory ===
					category.id
						? 'bg-primary text-white'
						: 'bg-gray-100 text-gray-700 hover:bg-gray-200'}"
				>
					{category.name}
				</button>
			{/each}
		</div>
	</div>

	<!-- Items Grid -->
	{#if loading}
		<div class="text-center py-12">
			<div class="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div>
			<p class="mt-4 text-gray-600">Loading items...</p>
		</div>
	{:else if items.length === 0}
		<div class="text-center py-12">
			<p class="text-gray-600">No items found</p>
		</div>
	{:else}
		<div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6 mb-8">
			{#each items as item}
				<div class="card cursor-pointer hover:shadow-md transition-shadow" on:click={() => viewItem(item.id)}>
					<div class="aspect-square bg-gray-200 relative">
						{#if item.images && item.images.length > 0}
							<img
								src={item.images[0].imageUrl}
								alt={item.title}
								class="w-full h-full object-cover"
							/>
						{:else}
							<div class="w-full h-full flex items-center justify-center text-gray-400">
								No Image
							</div>
						{/if}
						<div class="absolute top-2 right-2">
							<span
								class="px-2 py-1 text-xs font-medium rounded-full {item.condition === 'NEW'
									? 'bg-green-100 text-green-800'
									: item.condition === 'LIKE_NEW'
										? 'bg-blue-100 text-blue-800'
										: item.condition === 'GOOD'
											? 'bg-yellow-100 text-yellow-800'
											: 'bg-gray-100 text-gray-800'}"
							>
								{item.condition.replace('_', ' ')}
							</span>
						</div>
					</div>
					<div class="p-4">
						<h3 class="font-semibold text-gray-900 mb-1 truncate">{item.title}</h3>
						<p class="text-sm text-gray-600 mb-2 line-clamp-2">{item.description}</p>
						<div class="flex items-center justify-between">
							<span class="text-lg font-bold text-primary">{formatPrice(item.price)}</span>
							<span class="text-xs text-gray-500">{item.location}</span>
						</div>
					</div>
				</div>
			{/each}
		</div>

		<!-- Pagination -->
		{#if totalPages > 1}
			<div class="flex justify-center items-center gap-4">
				<button
					on:click={prevPage}
					disabled={currentPage === 1}
					class="btn-secondary disabled:opacity-50 disabled:cursor-not-allowed"
				>
					Previous
				</button>
				<span class="text-sm text-gray-600">
					Page {currentPage} of {totalPages}
				</span>
				<button
					on:click={nextPage}
					disabled={currentPage === totalPages}
					class="btn-secondary disabled:opacity-50 disabled:cursor-not-allowed"
				>
					Next
				</button>
			</div>
		{/if}
	{/if}
</div>
