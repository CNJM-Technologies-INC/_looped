<script lang="ts">
	import { onMount } from 'svelte';
	import { api, getUser } from '$lib/api';
	import { goto } from '$app/navigation';

	let user = getUser();
	let sales: any[] = [];
	let loading = true;
	let currentPage = 1;
	let totalPages = 1;

	onMount(async () => {
		if (!user) {
			goto('/login');
			return;
		}
		await loadSales();
	});

	async function loadSales() {
		loading = true;
		try {
			const response = await api.getSales(currentPage);
			if (response.success) {
				sales = response.sales;
				totalPages = response.totalPages || 1;
			}
		} catch (error) {
			console.error('Failed to load sales:', error);
		} finally {
			loading = false;
		}
	}

	async function markShipped(saleId: number) {
		if (!confirm('Mark this order as shipped?')) {
			return;
		}

		try {
			const response = await api.markShipped(saleId);
			if (response.success) {
				await loadSales();
				alert('Order marked as shipped!');
			} else {
				alert(response.message || 'Failed to mark as shipped');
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
			loadSales();
		}
	}

	function prevPage() {
		if (currentPage > 1) {
			currentPage--;
			loadSales();
		}
	}
</script>

<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
	<div class="mb-8">
		<h1 class="text-3xl font-bold text-gray-900">My Sales</h1>
		<p class="mt-2 text-gray-600">Manage your orders and sales</p>
	</div>

	{#if loading}
		<div class="text-center py-12">
			<div class="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div>
			<p class="mt-4 text-gray-600">Loading sales...</p>
		</div>
	{:else if sales.length === 0}
		<div class="text-center py-12">
			<p class="text-gray-600 mb-4">You haven't made any sales yet</p>
			<a href="/items/new" class="btn-primary">List an Item</a>
		</div>
	{:else}
		<div class="space-y-4 mb-8">
			{#each sales as sale}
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
							<p class="text-sm text-gray-600">Buyer</p>
							<p class="font-medium">{sale.buyerName}</p>
							<p class="text-sm text-gray-600">{sale.buyerPhone}</p>
						</div>
						<div>
							<p class="text-sm text-gray-600">Total Amount</p>
							<p class="text-2xl font-bold text-primary">{formatPrice(sale.totalAmount)}</p>
							{#if sale.status === 'COMPLETED'}
								<p class="text-xs text-green-600 mt-1">Payment Released</p>
							{:else}
								<p class="text-xs text-yellow-600 mt-1">Payment in Escrow</p>
							{/if}
						</div>
					</div>

					<div class="flex gap-2">
						{#if sale.whatsappUrl}
							<button on:click={() => openWhatsApp(sale.whatsappUrl)} class="btn-secondary">
								Contact Buyer
							</button>
						{/if}
						{#if sale.status === 'PAYMENT_CONFIRMED'}
							<button on:click={() => markShipped(sale.id)} class="btn-primary">
								Mark as Shipped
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
