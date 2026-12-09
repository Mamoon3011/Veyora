import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { getApiError } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import './ProductDetailPage.css';

const money = (value) => new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
}).format(Number(value || 0));

const preferredOrder = [
  'Electronics',
  'Home & Living',
  'Fashion & Accessories',
  'Personal Care',
  'Lifestyle & Stationery',
];

export default function ProductsPage() {
  const { user } = useAuth();
  const [products, setProducts] = useState([]);
  const [query, setQuery] = useState('');
  const [sort, setSort] = useState('featured');
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [addingId, setAddingId] = useState(null);

  const loadProducts = async () => {
    setLoading(true);
    setError('');
    try {
      const { data } = await api.get('/products');
      setProducts(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(getApiError(err, 'Could not load products. Please refresh the page.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadProducts(); }, []);

  const categoryFilters = useMemo(() => {
    const counts = new Map();
    products.forEach((product) => {
      const name = (product.categoryName || 'Veyora Select').trim();
      counts.set(name, (counts.get(name) || 0) + 1);
    });

    return [...counts.entries()]
      .sort(([nameA], [nameB]) => {
        const indexA = preferredOrder.indexOf(nameA);
        const indexB = preferredOrder.indexOf(nameB);
        if (indexA !== -1 || indexB !== -1) {
          if (indexA === -1) return 1;
          if (indexB === -1) return -1;
          return indexA - indexB;
        }
        return nameA.localeCompare(nameB);
      })
      .map(([name, count]) => ({ name, count }));
  }, [products]);

  const visibleProducts = useMemo(() => {
    const search = query.trim().toLowerCase();
    const filtered = products.filter((product) => {
      const categoryName = (product.categoryName || 'Veyora Select').trim();
      const matchesCategory = selectedCategory === 'all' || categoryName === selectedCategory;
      const matchesSearch = !search || [product.name, product.description, categoryName]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(search));
      return matchesCategory && matchesSearch;
    });

    if (sort === 'price-low') filtered.sort((a, b) => Number(a.price) - Number(b.price));
    if (sort === 'price-high') filtered.sort((a, b) => Number(b.price) - Number(a.price));
    if (sort === 'name') filtered.sort((a, b) => a.name.localeCompare(b.name));
    return filtered;
  }, [products, query, sort, selectedCategory]);

  const addToCart = async (product) => {
    setAddingId(product.id);
    setMessage('');
    setError('');
    try {
      await api.post('/cart/items', null, { params: { productId: product.id, quantity: 1 } });
      setMessage(`${product.name} has been added to your bag.`);
    } catch (err) {
      setError(getApiError(err, 'Could not add this product to your bag.'));
    } finally {
      setAddingId(null);
    }
  };

  const clearFilters = () => {
    setQuery('');
    setSelectedCategory('all');
    setSort('featured');
  };

  return (
    <div className="page-wrap catalog-page catalog-design-seven">
      <section className="trending-intro" aria-labelledby="catalog-title">
        <p className="eyebrow">THE VEYORA EDIT <span aria-hidden="true">·</span> THOUGHTFULLY SELECTED</p>
        <h1 id="catalog-title">Trending <em>Products.</em></h1>
        <p className="trending-intro-copy">Discover considered essentials for work, home and everything in between.</p>
        <div className="trending-intro-rule"><span>DESIGNED FOR YOUR EVERYDAY</span><span className="trending-intro-line" /><span>{loading ? 'CURATING THE EDIT' : `${products.length} PRODUCTS`}</span></div>
      </section>

      <section className="category-filter-section premium-category-section" aria-label="Browse products by category">
        <div className="category-filter-topline">
          <div>
            <p className="eyebrow">SHOP BY CATEGORY</p>
            <p className="category-filter-hint">Find something that fits your everyday.</p>
          </div>
          {selectedCategory !== 'all' && (
            <button className="category-reset-button" type="button" onClick={() => setSelectedCategory('all')}>
              View all products <span aria-hidden="true">↗</span>
            </button>
          )}
        </div>
        <div className="category-filter-list" role="group" aria-label="Product categories">
          <button
            type="button"
            className={`category-filter-button ${selectedCategory === 'all' ? 'active' : ''}`}
            aria-pressed={selectedCategory === 'all'}
            onClick={() => setSelectedCategory('all')}
          >
            <span className="category-filter-name">All products</span>
            <span className="category-filter-count">{products.length}</span>
          </button>
          {categoryFilters.map((category) => (
            <button
              type="button"
              className={`category-filter-button ${selectedCategory === category.name ? 'active' : ''}`}
              aria-pressed={selectedCategory === category.name}
              key={category.name}
              onClick={() => setSelectedCategory(category.name)}
            >
              <span className="category-filter-name">{category.name}</span>
              <span className="category-filter-count">{category.count}</span>
            </button>
          ))}
        </div>
      </section>

      <section className="trending-products-section" id="collection" aria-labelledby="trending-products-heading">
        <div className="trending-toolbar">
          <div className="trending-section-title">
            <p className="eyebrow">THE COLLECTION</p>
            <h2 id="trending-products-heading">{selectedCategory === 'all' ? 'Trending Products' : selectedCategory}</h2>
            <p className="catalog-result-count">
              {loading ? 'Preparing the collection…' : `Showing ${visibleProducts.length} of ${products.length} thoughtfully selected products`}
            </p>
          </div>
          <div className="catalog-tools premium-catalog-tools">
            <label className="search-box premium-search-box">
              <span aria-hidden="true">⌕</span>
              <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search products..." aria-label="Search products or categories" />
            </label>
            <label className="sort-box premium-sort-box">
              <span>Sort by</span>
              <select value={sort} onChange={(event) => setSort(event.target.value)} aria-label="Sort products">
                <option value="featured">Featured</option>
                <option value="price-low">Price: low to high</option>
                <option value="price-high">Price: high to low</option>
                <option value="name">Name: A to Z</option>
              </select>
            </label>
            {user?.role === 'CUSTOMER' && <Link className="button button-outline button-small premium-tool-link" to="/cart">My bag <span aria-hidden="true">↗</span></Link>}
            {user?.role === 'ADMIN' && <Link className="button button-outline button-small premium-tool-link" to="/admin">Manage store <span aria-hidden="true">↗</span></Link>}
          </div>
        </div>

        {message && <div className="alert alert-success" role="status">{message}</div>}
        {error && <div className="alert alert-error" role="alert">{error}</div>}

        {loading ? (
          <div className="loading-state">Curating the collection…</div>
        ) : (
          <div className="product-grid trending-product-grid">
            {visibleProducts.map((product, index) => (
              <article className="product-card premium-product-card" key={product.id}>
                <div className="premium-product-art">
                  {product.imageUrl ? (
                    <img
                      className="product-image premium-product-image"
                      src={product.imageUrl}
                      alt={product.name}
                      loading="lazy"
                      onError={(event) => { event.currentTarget.style.visibility = 'hidden'; }}
                    />
                  ) : (
                    <div className="premium-image-fallback" aria-hidden="true"><span>V</span></div>
                  )}
                  <span className="premium-product-index">VEYORA SELECT · {String(index + 1).padStart(2, '0')}</span>
                  <span className="premium-product-category">{product.categoryName || 'Veyora Select'}</span>
                </div>
                <div className="premium-product-info">
                  <div className="premium-product-meta">
                    <span>{product.categoryName || 'Veyora Select'}</span>
                    <span className={product.stock > 0 ? 'premium-stock' : 'premium-stock premium-stock-out'}>
                      {product.stock > 0 ? 'In stock' : 'Out of stock'}
                    </span>
                  </div>
                  <h3><Link className="premium-product-title-link" to={`/products/${product.id}`}>{product.name}</Link></h3>
                  <p className="premium-product-description">{product.description || 'A thoughtfully selected everyday essential.'}</p>
                  <Link className="premium-view-details" to={`/products/${product.id}`}>View details <span aria-hidden="true">↗</span></Link>
                  <div className="premium-product-buy-row">
                    <strong>{money(product.price)}</strong>
                    {user?.role === 'CUSTOMER' && (
                      <button
                        className="premium-add-button"
                        type="button"
                        disabled={product.stock < 1 || addingId === product.id}
                        onClick={() => addToCart(product)}
                      >
                        {addingId === product.id ? 'Adding…' : 'Add to bag'} <span aria-hidden="true">＋</span>
                      </button>
                    )}
                  </div>
                </div>
              </article>
            ))}
          </div>
        )}

        {!loading && visibleProducts.length === 0 && (
          <div className="empty-state premium-empty-state">
            <span className="empty-icon">⌕</span>
            <h3>No products found</h3>
            <p>Try a different search or browse all Veyora products.</p>
            <button className="button button-outline" type="button" onClick={clearFilters}>Clear filters</button>
          </div>
        )}
      </section>

      <section className="catalog-closing-note premium-closing-note">
        <img src="/brand/veyora-monogram.svg" alt="" aria-hidden="true" />
        <div>
          <p className="eyebrow">A VEYORA PROMISE</p>
          <h2>Good things, chosen with care.</h2>
          <p>Designed for your everyday. Made to feel right in it.</p>
        </div>
      </section>
    </div>
  );
}
