<script lang="ts">
	import { onMount } from 'svelte';
	import { api, getUser } from '$lib/api';
	import { goto } from '$app/navigation';

	let user = getUser();
	let purchases: any[] = [];
	let loading = true;
	let currentPage = 1;
	let totalPages = 1;

	onMount(async () => {
		if (!user) {
			goto('/login');
			return;
		}
		await loadPurchases();
	});

	async function loadPurchases() {
		loading = true;
		try {
			const response = await api.getPurchases(currentPage);
			if (response.success) {
				purchases = response.sales;
				totalPages = response.totalPages || 1;
			}
		} catch (error) {
			console.error('Failed to load purchases:', error);
		} finally {
			loading = false;
		}
	}

	async function confirmDelivery(saleId: number) {
		if (!confirm('Confirm that you have received this item?')) {
			return;
		}

		try {
			const response = await api.confirmDelivery(saleId);
			if (response.success) {
				await loadPurchases();
				alert('Delivery confirmed! Payment has been released to the seller.');
			} else {
				alert(response.message || 'Failed to confirm delivery');
			}
		} catch (error) {
			alert('An error occurred');
		}
	}

	function openWhatsApp(url: string) {
		window.open(url, '_blank');
	}

	function formatPrice(price: number): string {
		return new Intl.NumberFormat('en-KE', {
			style: 'currency',
			currency: 'KES'
		}).format(price);
	}

	function formatDate(dateString: string): string {
		return new Date(dateString).toLocaleDateString('en-KE', {
			year: 'numeric',
			month: 'short',
			day: 'numeric'
		});
	}

	function nextPage() {
		if (currentPage < totalPages) {
			currentPage++;
			loadPurchases();
		}
	}

	function prevPage() {
		if (currentPage > 1) {
			currentPage--;
			loadPurchases();
		}
	}
</script>

<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
	<div class="mb-8">
		<h1 class="text-3xl font-bold text-gray-900">My Purchases</h1>
		<p class="mt-2 text-gray-600">Track your orders and purchases</p>
	</div>

	{#if loading}
		<div class="text-center py-12">
			<div class="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div>
			<p class="mt-4 text-gray-600">Loading purchases...</p>
		</div>
	{:else if purchases.length === 0}
		<div class="text-center py-12">
			<p class="text-gray-600 mb-4">You haven't made any purchases yet</p>
			<a href="/" class="btn-primary">Start Shopping</a>
		</div>
	{:else}
		<div class="space-y-4 mb-8">
			{#each purchases as sale}
				<div class="card p-6">
					<div class="flex justify-between items-start mb-4">
						<div>
							<h3 class="text-lg font-semibold text-gray-900">{sale.itemTitle}</h3>
							<p class="text-sm text-gray-600">Order #{sale.id} • {formatDate(sale.createdAt)}</p>
						</div>
						<span
							class="px-3 py-1 text-sm font-medium rounded-full {sale.status === 'COMPLETED'
								? 'bg-green-100 text-green-800'
								: sale.status === 'CANCELLED'
									? 'bg-red-100 text-red-800'
									: sale.status === 'SHIPPED'
										? 'bg-blue-100 text-blue-800'
										: 'bg-yellow-100 text-yellow-800'}"
						>
							{sale.status}
						</span>
					</div>

					<div class="grid grid-cols-1 md:grid-cols-2 gap-4 mb-4">
						<div>
							<p class="text-sm text-gray-600">Seller</p>
							<p class="font-medium">{sale.sellerName}</p>
							<p class="text-sm text-gray-600">{sale.sellerPhone}</p>
						</div>
						<div>
							<p class="text-sm text-gray-600">Total Amount</p>
							<p class="text-2xl font-bold text-primary">{formatPrice(sale.totalAmount)}</p>
						</div>
					</div>

					<div class="flex gap-2">
						{#if sale.whatsappUrl}
							<button on:click={() => openWhatsApp(sale.whatsappUrl)} class="btn-secondary">
								Contact Seller
							</button>
						{/if}
						{#if sale.status === 'SHIPPED'}
							<button on:click={() => confirmDelivery(sale.id)} class="btn-primary">
								Confirm Delivery
							</button>
						{/if}
						<a href="/items/{sale.itemId}" class="btn-secondary">View Item</a>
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
