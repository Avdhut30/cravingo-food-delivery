package com.ait.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ait.app.dto.CartItemDto;
import com.ait.app.dto.CartItemDto2;
import com.ait.app.service.CartItemService;

@RestController
@RequestMapping("/api/cart/items")
public class CartItemController {
    @Autowired private com.ait.app.repository.CartItemRepository items;
    @Autowired private com.ait.app.repository.CartRepository carts;

    @org.springframework.web.bind.annotation.PutMapping("/{id}/quantity")
    @org.springframework.transaction.annotation.Transactional
    public void quantity(@PathVariable int id, @org.springframework.web.bind.annotation.RequestParam int quantity) {
        var item = items.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND,"Cart item not found"));
        com.ait.app.config.AccountAccess.require(item.getCart().getUser());
        if (quantity < 0 || quantity > 99) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"Quantity must be between 0 and 99");
        if (quantity > item.getQuantity() && (!item.getFoodItem().isAvailable() || !item.getFoodItem().getRestaurant().isOpen())) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,"This dish is currently unavailable");
        var cart = item.getCart();
        if (quantity == 0) { if(cart.getCartItems()!=null)cart.getCartItems().removeIf(entry -> entry.getId()==id); items.delete(item); }
        else { item.setQuantity(quantity); item.setSubtotal(item.getUnitPrice()*quantity); items.save(item); }
        items.flush();
        cart.setTotalAmount(items.findByCartId(cart.getId()).stream().mapToDouble(com.ait.app.entity.CartItem::getSubtotal).sum());
    }

	@Autowired
	private CartItemService cartItemService;

	@PostMapping
	public ResponseEntity<String> saveCartItem(@RequestBody CartItemDto dto) {

		cartItemService.saveCartItem(dto);

		return new ResponseEntity<>("Cart item added successfully", HttpStatus.CREATED);
	}

	@GetMapping("/{id}")
	public ResponseEntity<CartItemDto2> getCartItem(@PathVariable int id) {

		CartItemDto2 cartItem = cartItemService.getCartItem(id);

		return new ResponseEntity<>(cartItem, HttpStatus.OK);
	}

	@GetMapping
	public ResponseEntity<List<CartItemDto2>> getAllCartItems() {

		List<CartItemDto2> cartItems = cartItemService.getAllCartItems();

		return new ResponseEntity<>(cartItems, HttpStatus.OK);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteCartItem(@PathVariable int id) {

		cartItemService.deleteCartItem(id);

		return new ResponseEntity<>("Cart item deleted successfully", HttpStatus.OK);
	}

	@DeleteMapping
	public ResponseEntity<String> deleteAllCartItems() {

		cartItemService.deleteAllCartItems();

		return new ResponseEntity<>("All cart items deleted successfully", HttpStatus.OK);
	}
}
