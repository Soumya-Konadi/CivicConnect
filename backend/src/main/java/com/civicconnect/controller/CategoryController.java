package com.civicconnect.controller;
import com.civicconnect.dto.Dtos.CategoryRequest;
import com.civicconnect.entity.Category;
import com.civicconnect.exception.ApiException;
import com.civicconnect.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryRepository categories;
    public CategoryController(CategoryRepository categories){this.categories=categories;}
    @GetMapping public List<Category> all(){return categories.findAll();}
    @PostMapping @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Category> create(@Valid @RequestBody CategoryRequest r){Category c=new Category();c.setName(r.name());c.setDescription(r.description());return ResponseEntity.status(HttpStatus.CREATED).body(categories.save(c));}
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public Category update(@PathVariable @NonNull Long id,@Valid @RequestBody CategoryRequest r){Category c=categories.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Category not found"));c.setName(r.name());c.setDescription(r.description());return categories.save(c);}
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<Void> delete(@PathVariable @NonNull Long id){categories.deleteById(id);return ResponseEntity.noContent().build();}
}
