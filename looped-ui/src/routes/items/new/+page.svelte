<script lang="ts">
	import { onMount } from 'svelte';
	import { api, getUser } from '$lib/api';
	import { goto } from '$app/navigation';

	let user = getUser();
	let categories: any[] = [];
	let formData = {
		title: '',
		description: '',
		price: '',
		categoryId: '',
		condition: 'GOOD',
		location: ''
	};
	let error = '';
	let loading = false;

	onMount(async () => {
		if (!user) {
			goto('/login');
			return;
		}
		await loadCategories();
	});

	async function loadCategories() {
		try {
			const response = await api.getCategories();
			if (response.success) {
				categories = response.categories;
			}
		} catch (err) {
			console.error('Failed to load categories:', err);
		}
	}

	async function handleSubmit() {
		if (
			!formData.title ||
			!formData.description ||
			!formData.price ||
			!formData.categoryId ||
			!formData.location
		) {
			error = 'Please fill in all fields';
			return;
		}

		const price = parseFloat(formData.price);
		if (isNaN(price) || price <= 0) {
			error = 'Please enter a valid price';
			return;
		}

		loading = true;
		error = '';

		try {
			const response = await api.createItem({
				title: formData.title,
				description: formData.description,
				price: price,
				categoryId: parseInt(formData.categoryId),
				condition: formData.condition,
				location: formData.location
			});

			if (response.success) {
				goto('/my-items');
			} else {
				error = response.message || 'Failed to create item';
			}
		} catch (err) {
			error = 'An error occurred. Please try again.';
		} finally {
			loading = false;
		}
	}
</script>

<div class="max-w-3xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
	<div class="mb-8">
		<h1 class="text-3xl font-bold text-gray-900">List a New Item</h1>
		<p class="mt-2 text-gray-600">Fill in the details to list your item for sale</p>
	</div>

	<div class="card p-8">
		<form on:submit|preventDefault={handleSubmit} class="space-y-6">
			{#if error}
				<div class="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
					{error}
				</div>
			{/if}

			<div>
				<label for="title" class="label">Title</label>
				<input
					id="title"
					type="text"
					bind:value={formData.title}
					required
					class="input"
					placeholder="e.g., iPhone 12 Pro Max"
				/>
			</div>

			<div>
				<label for="description" class="label">Description</label>
				<textarea
					id="description"
					bind:value={formData.description}
					required
					rows="5"
					class="input"
					placeholder="Describe your item in detail..."
				></textarea>
			</div>

			<div class="grid grid-cols-1 sm:grid-cols-2 gap-6">
				<div>
					<label for="price" class="label">Price (KES)</label>
					<input
						id="price"
						type="number"
						bind:value={formData.price}
						required
						min="1"
						step="0.01"
						class="input"
						placeholder="10000"
					/>
				</div>

				<div>
					<label for="condition" class="label">Condition</label>
					<select id="condition" bind:value={formData.condition} required class="input">
						<option value="NEW">New</option>
						<option value="LIKE_NEW">Like New</option>
						<option value="GOOD">Good</option>
						<option value="FAIR">Fair</option>
						<option value="POOR">Poor</option>
					</select>
				</div>
			</div>

			<div>
				<label for="categoryId" class="label">Category</label>
				<select id="categoryId" bind:value={formData.categoryId} required class="input">
					<option value="">Select a category</option>
					{#each categories as category}
						<option value={category.id}>{category.name}</option>
					{/each}
				</select>
			</div>

			<div>
				<label for="location" class="label">Location</label>
				<input
					id="location"
					type="text"
					bind:value={formData.location}
					required
					class="input"
					placeholder="e.g., Nairobi, Westlands"
				/>
			</div>

			<div class="flex gap-4">
				<button type="submit" disabled={loading} class="btn-primary flex-1">
					{loading ? 'Creating...' : 'List Item'}
				</button>
				<a href="/my-items" class="btn-secondary flex-1 text-center">Cancel</a>
			</div>
		</form>
	</div>
</div>
