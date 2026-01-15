package ke.co.looped.domain.sales;

import ke.co.looped.config.AppConfig;
import ke.co.looped.domain.items.Item;
import ke.co.looped.domain.items.ItemRepository;
import ke.co.looped.util.Logger;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sale Service - Business logic for sales and escrow
 */
public class SaleService {
    private static final Logger logger = Logger.getLogger(SaleService.class);
    private final SaleRepository saleRepository;
    private final ItemRepository itemRepository;
    
    public SaleService(SaleRepository saleRepository, ItemRepository itemRepository) {
        this.saleRepository = saleRepository;
        this.itemRepository = itemRepository;
    }
    
    /**
     * Initiate sale (checkout)
     */
    public Map<String, Object> initiateSale(int itemId, int buyerId) {
        Map<String, Object> response = new HashMap<>();
        
        // Get item
        Item item = itemRepository.findById(itemId);
        if (item == null) {
            response.put("success", false);
            response.put("message", "Item not found");
            return response;
        }
        
        // Check if item is available
        if (!item.isAvailable()) {
            response.put("success", false);
            response.put("message", "Item is not available for sale");
            return response;
        }
        
        // Check if buyer is not the seller
        if (item.getSellerId().equals(buyerId)) {
            response.put("success", false);
            response.put("message", "You cannot buy your own item");
            return response;
        }
        
        // Create sale
        Sale sale = new Sale();
        sale.setItemId(itemId);
        sale.setSellerId(item.getSellerId());
        sale.setBuyerId(buyerId);
        sale.setAmount(item.getPrice());
        sale.setCurrencyCode(item.getCurrencyCode());
        sale.setStatus("initiated");
        
        Sale created = saleRepository.create(sale);
        if (created == null) {
            response.put("success", false);
            response.put("message", "Failed to create sale");
            return response;
        }
        
        // Create escrow transaction
        EscrowTransaction escrow = new EscrowTransaction();
        escrow.setSaleId(created.getSaleId());
        escrow.setAmount(item.getPrice());
        escrow.setCurrencyCode(item.getCurrencyCode());
        escrow.setStatus("pending");
        
        EscrowTransaction createdEscrow = saleRepository.createEscrow(escrow);
        if (createdEscrow == null) {
            logger.warn("Failed to create escrow for sale: {}", created.getSaleId());
        }
        
        // Update item status to pending
        item.setStatus("pending");
        itemRepository.update(item);
        
        // Get full sale details
        Sale fullSale = saleRepository.findById(created.getSaleId());
        
        // Generate WhatsApp checkout URL
        String whatsappUrl = generateWhatsAppCheckoutUrl(fullSale, item);
        
        logger.info("Sale initiated: {} for item: {}", created.getSaleId(), itemId);
        
        response.put("success", true);
        response.put("message", "Sale initiated successfully");
        response.put("sale", buildSaleResponse(fullSale));
        response.put("whatsappUrl", whatsappUrl);
        response.put("instructions", "Click the WhatsApp link to contact the seller and arrange payment to the admin.");
        
        return response;
    }
    
    /**
     * Generate WhatsApp checkout URL
     */
    private String generateWhatsAppCheckoutUrl(Sale sale, Item item) {
        String adminPhone = AppConfig.get("whatsapp.admin.phone", "+254700000000");
        
        // Remove + and spaces from phone number
        adminPhone = adminPhone.replace("+", "").replace(" ", "");
        
        // Build message
        StringBuilder message = new StringBuilder();
        message.append("Hello! I'm interested in purchasing:\n\n");
        message.append("*Item:* ").append(item.getTitle()).append("\n");
        message.append("*Price:* ").append(item.getCurrencyCode()).append(" ").append(item.getPrice()).append("\n");
        message.append("*Sale ID:* ").append(sale.getSaleId()).append("\n\n");
        message.append("*Seller:* ").append(sale.getSellerName()).append("\n");
        message.append("*Seller Phone:* ").append(sale.getSellerPhone() != null ? sale.getSellerPhone() : "Not provided").append("\n\n");
        message.append("I would like to proceed with the payment through escrow.");
        
        // URL encode the message
        String encodedMessage;
        try {
            encodedMessage = URLEncoder.encode(message.toString(), StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            logger.error("Failed to encode WhatsApp message", e);
            encodedMessage = "Hello";
        }
        
        // Generate WhatsApp URL
        return "https://wa.me/" + adminPhone + "?text=" + encodedMessage;
    }
    
    /**
     * Mark sale as shipped (seller action)
     */
    public Map<String, Object> markShipped(int saleId, int sellerId) {
        Map<String, Object> response = new HashMap<>();
        
        Sale sale = saleRepository.findById(saleId);
        if (sale == null) {
            response.put("success", false);
            response.put("message", "Sale not found");
            return response;
        }
        
        // Check if user is the seller
        if (!sale.getSellerId().equals(sellerId)) {
            response.put("success", false);
            response.put("message", "Only the seller can mark item as shipped");
            return response;
        }
        
        // Check if sale can be marked as shipped
        if (!sale.canMarkShipped()) {
            response.put("success", false);
            response.put("message", "Sale cannot be marked as shipped in current status: " + sale.getStatus());
            return response;
        }
        
        boolean updated = saleRepository.markShipped(saleId);
        if (!updated) {
            response.put("success", false);
            response.put("message", "Failed to mark sale as shipped");
            return response;
        }
        
        logger.info("Sale marked as shipped: {}", saleId);
        
        response.put("success", true);
        response.put("message", "Sale marked as shipped successfully");
        response.put("sale", buildSaleResponse(saleRepository.findById(saleId)));
        
        return response;
    }
    
    /**
     * Confirm delivery (buyer action)
     */
    public Map<String, Object> confirmDelivery(int saleId, int buyerId) {
        Map<String, Object> response = new HashMap<>();
        
        Sale sale = saleRepository.findById(saleId);
        if (sale == null) {
            response.put("success", false);
            response.put("message", "Sale not found");
            return response;
        }
        
        // Check if user is the buyer
        if (!sale.getBuyerId().equals(buyerId)) {
            response.put("success", false);
            response.put("message", "Only the buyer can confirm delivery");
            return response;
        }
        
        // Check if sale can be confirmed
        if (!sale.canConfirmDelivery()) {
            response.put("success", false);
            response.put("message", "Sale cannot be confirmed in current status: " + sale.getStatus());
            return response;
        }
        
        // Confirm delivery
        boolean updated = saleRepository.confirmDelivery(saleId);
        if (!updated) {
            response.put("success", false);
            response.put("message", "Failed to confirm delivery");
            return response;
        }
        
        // Get escrow
        EscrowTransaction escrow = saleRepository.findEscrowBySale(saleId);
        if (escrow != null && escrow.canRelease()) {
            // Auto-release escrow when buyer confirms delivery
            saleRepository.releaseEscrow(escrow.getEscrowId(), buyerId, "Auto-released on buyer confirmation");
        }
        
        // Complete the sale
        saleRepository.completeSale(saleId);
        
        // Update item status to sold
        Item item = itemRepository.findById(sale.getItemId());
        if (item != null) {
            item.setStatus("sold");
            itemRepository.update(item);
        }
        
        logger.info("Delivery confirmed for sale: {}", saleId);
        
        response.put("success", true);
        response.put("message", "Delivery confirmed successfully. Escrow funds released to seller.");
        response.put("sale", buildSaleResponse(saleRepository.findById(saleId)));
        
        return response;
    }
    
    /**
     * Get sale by ID
     */
    public Map<String, Object> getSale(int saleId, int userId) {
        Map<String, Object> response = new HashMap<>();
        
        Sale sale = saleRepository.findById(saleId);
        if (sale == null) {
            response.put("success", false);
            response.put("message", "Sale not found");
            return response;
        }
        
        // Check if user is involved in the sale
        if (!sale.getSellerId().equals(userId) && !sale.getBuyerId().equals(userId)) {
            response.put("success", false);
            response.put("message", "You don't have permission to view this sale");
            return response;
        }
        
        // Get escrow
        EscrowTransaction escrow = saleRepository.findEscrowBySale(saleId);
        
        response.put("success", true);
        response.put("sale", buildSaleResponse(sale));
        response.put("escrow", escrow);
        
        return response;
    }
    
    /**
     * Get buyer's purchases
     */
    public Map<String, Object> getBuyerPurchases(int buyerId, int page, int pageSize) {
        Map<String, Object> response = new HashMap<>();
        
        int offset = (page - 1) * pageSize;
        List<Sale> sales = saleRepository.findByBuyer(buyerId, pageSize, offset);
        
        response.put("success", true);
        response.put("sales", sales.stream().map(this::buildSaleResponse).toList());
        response.put("page", page);
        response.put("pageSize", pageSize);
        response.put("count", sales.size());
        
        return response;
    }
    
    /**
     * Get seller's sales
     */
    public Map<String, Object> getSellerSales(int sellerId, int page, int pageSize) {
        Map<String, Object> response = new HashMap<>();
        
        int offset = (page - 1) * pageSize;
        List<Sale> sales = saleRepository.findBySeller(sellerId, pageSize, offset);
        
        response.put("success", true);
        response.put("sales", sales.stream().map(this::buildSaleResponse).toList());
        response.put("page", page);
        response.put("pageSize", pageSize);
        response.put("count", sales.size());
        
        return response;
    }
    
    /**
     * Cancel sale
     */
    public Map<String, Object> cancelSale(int saleId, int userId, String reason) {
        Map<String, Object> response = new HashMap<>();
        
        Sale sale = saleRepository.findById(saleId);
        if (sale == null) {
            response.put("success", false);
            response.put("message", "Sale not found");
            return response;
        }
        
        // Check if user is involved in the sale
        if (!sale.getSellerId().equals(userId) && !sale.getBuyerId().equals(userId)) {
            response.put("success", false);
            response.put("message", "You don't have permission to cancel this sale");
            return response;
        }
        
        // Check if sale can be cancelled
        if (!sale.isActive()) {
            response.put("success", false);
            response.put("message", "Sale cannot be cancelled in current status: " + sale.getStatus());
            return response;
        }
        
        boolean cancelled = saleRepository.cancelSale(saleId, reason);
        if (!cancelled) {
            response.put("success", false);
            response.put("message", "Failed to cancel sale");
            return response;
        }
        
        // Update item status back to available
        Item item = itemRepository.findById(sale.getItemId());
        if (item != null) {
            item.setStatus("available");
            itemRepository.update(item);
        }
        
        logger.info("Sale cancelled: {} by user: {}", saleId, userId);
        
        response.put("success", true);
        response.put("message", "Sale cancelled successfully");
        
        return response;
    }
    
    /**
     * Build sale response
     */
    private Map<String, Object> buildSaleResponse(Sale sale) {
        Map<String, Object> saleMap = new HashMap<>();
        saleMap.put("saleId", sale.getSaleId());
        saleMap.put("itemId", sale.getItemId());
        saleMap.put("itemName", sale.getItemName());
        saleMap.put("amount", sale.getAmount());
        saleMap.put("currencyCode", sale.getCurrencyCode());
        saleMap.put("status", sale.getStatus());
        saleMap.put("createdAt", sale.getCreatedAt());
        saleMap.put("updatedAt", sale.getUpdatedAt());
        
        // Seller info
        Map<String, Object> seller = new HashMap<>();
        seller.put("sellerId", sale.getSellerId());
        seller.put("name", sale.getSellerName());
        seller.put("email", sale.getSellerEmail());
        seller.put("phone", sale.getSellerPhone());
        saleMap.put("seller", seller);
        
        // Buyer info
        Map<String, Object> buyer = new HashMap<>();
        buyer.put("buyerId", sale.getBuyerId());
        buyer.put("name", sale.getBuyerName());
        buyer.put("email", sale.getBuyerEmail());
        buyer.put("phone", sale.getBuyerPhone());
        saleMap.put("buyer", buyer);
        
        // Timestamps
        if (sale.getShippedAt() != null) saleMap.put("shippedAt", sale.getShippedAt());
        if (sale.getDeliveredAt() != null) saleMap.put("deliveredAt", sale.getDeliveredAt());
        if (sale.getCompletedAt() != null) saleMap.put("completedAt", sale.getCompletedAt());
        if (sale.getCancelledAt() != null) {
            saleMap.put("cancelledAt", sale.getCancelledAt());
            saleMap.put("cancellationReason", sale.getCancellationReason());
        }
        
        return saleMap;
    }
}
