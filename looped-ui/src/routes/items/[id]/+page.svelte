<script lang="ts">
	import { onMount } from 'svelte';
	import { page } from '$app/stores';
	import { api, getUser } from '$lib/api';
	import { goto } from '$app/navigation';

	let item: any = null;
	let loading = true;
	let error = '';
	let user = getUser();
	let selectedImage = 0;
	let checkingOut = false;

	onMount(async () => {
		const itemId = parseInt($page.params.id);
		await loadItem(itemId);
	});

	async function loadItem(itemId: number) {
		loading = true;
		try {
			const response = await api.getItem(itemId);
			if (response.success) {
				item = response.item;
			} else {
				error = 'Item not found';
			}
		} catch (err) {
			error = 'Failed to load item';
		} finally {
			loading = false;
		}
	}

	async function handleCheckout() {
		if (!user) {
			goto('/login');
			return;
		}

		checkingOut = true;
		try {
			const response = await api.checkout(item.id);
			if (response.success) {
				const sale = response.sale;
				// Open WhatsApp URL
				if (sale.whatsappUrl) {
					window.open(sale.whatsappUrl, '_blank');
				}
				goto(`/purchases`);
			} else {
				alert(response.message || 'Checkout failed');
			}
		} catch (err) {
			alert('An error occurred during checkout');
		} finally {
			checkingOut = false;
		}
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
			month: 'long',
			day: 'numeric'
		});
	}
</script>

{#if loading}
	<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 text-center">
		<div class="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div>
		<p class="mt-4 text-gray-600">Loading item...</p>
	</div>
{:else if error}
	<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 text-center">
		<p class="text-red-600">{error}</p>
		<a href="/" class="btn-primary mt-4">Back to Browse</a>
	</div>
{:else if item}
	<div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
		<div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
			<!-- Images -->
			<div>
				<div class="card mb-4">
					<div class="aspect-square bg-gray-200">
						{#if item.images && item.images.length > 0}
							<img
								src={item.images[selectedImage].imageUrl}
								alt={item.title}
								class="w-full h-full object-cover"
							/>
						{:else}
							<div class="w-full h-full flex items-center justify-center text-gray-400">
								No Image
							</div>
						{/if}
					</div>
				</div>
				{#if item.images && item.images.length > 1}
					<div class="grid grid-cols-4 gap-2">
						{#each item.images as image, index}
							<button
								on:click={() => (selectedImage = index)}
								class="card aspect-square {selectedImage === index
									? 'ring-2 ring-primary'
									: ''}"
							>
								<img src={image.imageUrl} alt={item.title} class="w-full h-full object-cover" />
							</button>
						{/each}
					</div>
				{/if}
			</div>

			<!-- Details -->
			<div>
				<div class="mb-4">
					<h1 class="text-3xl font-bold text-gray-900 mb-2">{item.title}</h1>
					<div class="flex items-center gap-4 text-sm text-gray-600">
						<span>Listed {formatDate(item.createdAt)}</span>
						<span>•</span>
						<span>{item.location}</span>
					</div>
				</div>

				<div class="card p-6 mb-6">
					<div class="text-3xl font-bold text-primary mb-4">{formatPrice(item.price)}</div>
					<div class="flex items-center gap-2 mb-4">
						<span class="text-sm font-medium text-gray-700">Condition:</span>
						<span
							class="px-3 py-1 text-sm font-medium rounded-full {item.condition === 'NEW'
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

					{#if user && user.id !== item.sellerId && item.status === 'AVAILABLE'}
						<button on:click={handleCheckout} disabled={checkingOut} class="btn-primary w-full">
							{checkingOut ? 'Processing...' : 'Buy Now'}
						</button>
					{:else if !user}
						<a href="/login" class="btn-primary w-full text-center">Sign in to Buy</a>
					{:else if user.id === item.sellerId}
						<div class="text-center text-gray-600">This is your item</div>
					{:else if item.status !== 'AVAILABLE'}
						<div class="text-center text-gray-600">This item is no longer available</div>
					{/if}
				</div>

				<div class="card p-6 mb-6">
					<h2 class="text-lg font-semibold text-gray-900 mb-3">Description</h2>
					<p class="text-gray-700 whitespace-pre-wrap">{item.description}</p>
				</div>

				<div class="card p-6">
					<h2 class="text-lg font-semibold text-gray-900 mb-3">Seller Information</h2>
					<div class="space-y-2 text-sm">
						<div class="flex justify-between">
							<span class="text-gray-600">Name:</span>
							<span class="font-medium">{item.sellerName}</span>
						</div>
						<div class="flex justify-between">
							<span class="text-gray-600">Phone:</span>
							<span class="font-medium">{item.sellerPhone}</span>
						</div>
					</div>
				</div>
			</div>
		</div>
	</div>
{/if}
