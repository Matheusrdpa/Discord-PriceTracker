package bot.preco.pricebot.services;

import bot.preco.pricebot.models.Product;
import bot.preco.pricebot.repositories.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }


    @Cacheable(value = "productsList", unless = "#result.isEmpty()")
    public List<Product> findAll() {
        return productRepository.findAll();
    }


    @Cacheable(value = "productsByUrl", key = "#url")
    public Optional<Product> findByUrl(String url) {
        return productRepository.findByUrl(url);
    }


    @Transactional
    @CachePut(value = "productsByUrl", key = "#product.url")
    @CacheEvict(value = "productsList", allEntries = true)
    public Product save(Product product) {
        return productRepository.save(product);
    }


    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(value = "productsByUrl", key = "#url"),
                    @CacheEvict(value = "productsList", allEntries = true)
            }
    )
    public void deleteByUrl(String url) {
        productRepository.deleteByUrl(url);
    }
}
