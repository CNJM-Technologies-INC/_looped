<script lang="ts">
	import { onMount } from 'svelte';
	import { api, getUser } from '$lib/api';
	import { goto } from '$app/navigation';

	let user = getUser();
	let items: any[] = [];
	let loading = true;
	let currentPage = 1;
	let totalPages = 1;

	onMount(async () => {
		if (!user) {
			goto('/login');
			return;
		}
		await loadItems();
	});

	async function loadItems() {
		loading = true;
		try {
			const response = await api.getMyItems(currentPage);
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

	async function deleteItem(itemId: number) {
		if (!confirm('Are you sure you want to delete this item?')) {
			return;
		}

		try {
			const response = await api.deleteItem(itemId);
			if (response.success) {
				await loadItems();
			} else {
				alert(response.message || 'Failed to delete item');
			}
		} catch (error) {
			alert('An error occurred while deleting the item');
		}
	}

	function formatPrice(price: number): string {
		return new Intl.NumberFormat('en-KE', {
			style: 'currency',
			currency: 'KES'
		}).format(price);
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
</script>

<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
	<div class="flex justify-between items-center mb-8">
		<div>
			<h1 class="text-3xl font-bold text-gray-900">My Items</h1>
			<p class="mt-2 text-gray-600">Manage your listed items</p>
		</div>
		<a href="/items/new" class="btn-primary">List New Item</a>
	</div>

	{#if loading}
		<div class="text-center py-12">
			<div class="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div>
			<p class="mt-4 text-gray-600">Loading items...</p>
		</div>
	{:else if items.length === 0}
		<div class="text-center py-12">
			<p class="text-gray-600 mb-4">You haven't listed any items yet</p>
			<a href="/items/new" class="btn-primary">List Your First Item</a>
		</div>
	{:else}
		<div class="space-y-4 mb-8">
			{#each items as item}
				<div class="card p-6">
					<div class="flex gap-6">
						<div class="w-32 h-32 flex-shrink-0 bg-gray-200 rounded">
							{#if item.images && item.images.length > 0}
								<img
									src={item.images[0].imageUrl}
									alt={item.title}
									class="w-full h-full object-cover rounded"
								/>
							{:else}
								<div class="w-full h-full flex items-center justify-center text-gray-400 text-sm">
									No Image
								</div>
							{/if}
						</div>

						<div class="flex-1">
							<div class="flex justify-between items-start mb-2">
								<div>
									<h3 class="text-xl font-semibold text-gray-900">{item.title}</h3>
									<p class="text-sm text-gray-600 mt-1">{item.location}</p>
								</div>
								<div class="flex items-center gap-2">
									<span
										class="px-3 py-1 text-sm font-medium rounded-full {item.status ===
										'AVAILABLE'
											? 'bg-green-100 text-green-800'
											: item.status === 'SOLD'
												? 'bg-gray-100 text-gray-800'
												: 'bg-yellow-100 text-yellow-800'}"
									>
										{item.status}
									</span>
								</div>
							</div>

							<p class="text-gray-700 mb-3 line-clamp-2">{item.description}</p>

							<div class="flex justify-between items-center">
								<span class="text-2xl font-bold text-primary">{formatPrice(item.price)}</span>
								<div class="flex gap-2">
									<a href="/items/{item.id}" class="btn-secondary">View</a>
									{#if item.status === 'AVAILABLE'}
										<button on:click={() => deleteItem(item.id)} class="btn-secondary text-red-600">
											Delete
										</button>
									{/if}
								</div>
							</div>
						</div>
					</div>
				</div>
			{/each}
		</div>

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
