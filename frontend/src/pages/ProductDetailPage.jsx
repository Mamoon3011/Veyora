import { useEffect, useMemo, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import api, { getApiError } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import './ProductDetailPage.css';

const money = (value) => new Intl.NumberFormat('en-IN', {
  style: 'currency', currency: 'INR', minimumFractionDigits: 2, maximumFractionDigits: 2,
}).format(Number(value || 0));

const dateLabel = (value) => {
  if (!value) return 'Recently';
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? 'Recently' : new Intl.DateTimeFormat('en-IN', { day: 'numeric', month: 'short', year: 'numeric' }).format(date);
};

function Stars({ value = 0, large = false }) {
  const rounded = Math.round(Number(value));
  return (
    <span className={`detail-stars ${large ? 'detail-stars-large' : ''}`} aria-label={`${Number(value).toFixed(1)} out of 5 stars`}>
      {'★'.repeat(rounded)}<span>{'★'.repeat(5 - rounded)}</span>
    </span>
  );
}

export default function ProductDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const [product, setProduct] = useState(null);
  const [images, setImages] = useState([]);
  const [activeImage, setActiveImage] = useState(0);
  const [reviewSummary, setReviewSummary] = useState({ averageRating: 0, totalReviews: 0, canReview: false, reviews: [] });
  const [relatedProducts, setRelatedProducts] = useState([]);
  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState('');
  const [loading, setLoading] = useState(true);
  const [adding, setAdding] = useState(false);
  const [submittingReview, setSubmittingReview] = useState(false);
  const [galleryPath, setGalleryPath] = useState('');
  const [galleryAltText, setGalleryAltText] = useState('');
  const [addingImage, setAddingImage] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const loadPage = async () => {
    setLoading(true);
    setError('');
    try {
      const [productResult, imageResult, reviewResult, allProductsResult] = await Promise.all([
        api.get(`/products/${id}`),
        api.get(`/products/${id}/images`).catch(() => ({ data: [] })),
        api.get(`/reviews/${id}`).catch(() => ({ data: { averageRating: 0, totalReviews: 0, canReview: user?.role === 'CUSTOMER', reviews: [] } })),
        api.get('/products').catch(() => ({ data: [] })),
      ]);
      const current = productResult.data;
      setProduct(current);
      const receivedImages = Array.isArray(imageResult.data) ? imageResult.data : [];
      const combinedImages = receivedImages.length
        ? receivedImages
        : (current.imageUrl ? [{ imageUrl: current.imageUrl, altText: current.name, displayOrder: 0 }] : []);
      setImages(combinedImages);
      setActiveImage(0);
      setReviewSummary(reviewResult.data || { averageRating: 0, totalReviews: 0, canReview: false, reviews: [] });
      setRelatedProducts((Array.isArray(allProductsResult.data) ? allProductsResult.data : [])
        .filter((item) => item.id !== current.id && item.categoryId === current.categoryId).slice(0, 4));
    } catch (err) {
      setError(getApiError(err, 'We could not load this product. Please try again.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadPage(); }, [id]);

  const currentImage = images[activeImage] || images[0];
  const stockLabel = useMemo(() => {
    if (!product) return '';
    if (product.stock < 1) return 'Currently unavailable';
    if (product.stock <= 5) return `Only ${product.stock} left in stock`;
    return 'In stock and ready to ship';
  }, [product]);

  const addToBag = async () => {
    if (!product) return;
    setAdding(true); setMessage(''); setError('');
    try {
      await api.post('/cart/items', null, { params: { productId: product.id, quantity: 1 } });
      setMessage(`${product.name} has been added to your bag.`);
    } catch (err) {
      setError(getApiError(err, 'Could not add this product to your bag.'));
    } finally {
      setAdding(false);
    }
  };

  const addGalleryImage = async (event) => {
    event.preventDefault();
    setAddingImage(true); setMessage(''); setError('');
    try {
      await api.post(`/products/${id}/images`, {
        imageUrl: galleryPath.trim(),
        altText: galleryAltText.trim() || product.name,
        displayOrder: images.length,
      });
      const { data } = await api.get(`/products/${id}/images`);
      setImages(Array.isArray(data) ? data : []);
      setActiveImage(Math.max((Array.isArray(data) ? data.length : 1) - 1, 0));
      setGalleryPath(''); setGalleryAltText('');
      setMessage('The additional product image has been added to the gallery.');
    } catch (err) {
      setError(getApiError(err, 'The gallery image could not be added.'));
    } finally {
      setAddingImage(false);
    }
  };

  const submitReview = async (event) => {
    event.preventDefault();
    setSubmittingReview(true); setMessage(''); setError('');
    try {
      await api.post(`/reviews/${id}`, { rating, comment: comment.trim() });
      setComment('');
      setRating(5);
      setMessage('Thank you. Your review has been published.');
      const { data } = await api.get(`/reviews/${id}`);
      setReviewSummary(data);
    } catch (err) {
      setError(getApiError(err, 'Your review could not be submitted. Please try again.'));
    } finally {
      setSubmittingReview(false);
    }
  };

  if (loading) return <div className="page-wrap product-detail-page"><div className="detail-loading">Loading product details…</div></div>;
  if (!product) return (
    <div className="page-wrap product-detail-page">
      <div className="detail-error"><p>{error || 'This product could not be found.'}</p><Link className="button button-primary" to="/products">Back to products</Link></div>
    </div>
  );

  return (
    <div className="page-wrap product-detail-page">
      <nav className="detail-breadcrumbs" aria-label="Breadcrumb">
        <Link to="/products">Discover</Link><span>/</span><Link to="/products">{product.categoryName}</Link><span>/</span><strong>{product.name}</strong>
      </nav>

      {message && <div className="alert alert-success" role="status">{message} {message.includes('added') && <Link to="/cart">View bag ↗</Link>}</div>}
      {error && <div className="alert alert-error" role="alert">{error}</div>}

      <section className="product-detail-layout" aria-labelledby="product-detail-title">
        <div className="detail-gallery">
          <div className="detail-main-image">
            {currentImage?.imageUrl ? (
              <img src={currentImage.imageUrl} alt={currentImage.altText || product.name} onError={(event) => { event.currentTarget.style.display = 'none'; }} />
            ) : <div className="detail-image-fallback"><span>V</span><small>VEYORA SELECT</small></div>}
            <span className="detail-image-index">{String(activeImage + 1).padStart(2, '0')} / {String(Math.max(images.length, 1)).padStart(2, '0')}</span>
          </div>
          {images.length > 1 && (
            <div className="detail-thumbnails" aria-label="Product images">
              {images.map((image, index) => (
                <button type="button" key={`${image.id || image.imageUrl}-${index}`} className={activeImage === index ? 'active' : ''}
                  onClick={() => setActiveImage(index)} aria-label={`Show image ${index + 1}`} aria-pressed={activeImage === index}>
                  <img src={image.imageUrl} alt={image.altText || `${product.name} view ${index + 1}`} />
                </button>
              ))}
            </div>
          )}
          {user?.role === 'ADMIN' && (
            <details className="detail-admin-gallery">
              <summary>＋ Add another product image</summary>
              <form onSubmit={addGalleryImage}>
                <label htmlFor="gallery-image-path">Image path or HTTPS URL</label>
                <input id="gallery-image-path" value={galleryPath} onChange={(event) => setGalleryPath(event.target.value)} placeholder="/images/products/example-detail.svg" required maxLength={500} />
                <label htmlFor="gallery-image-alt">Image description</label>
                <input id="gallery-image-alt" value={galleryAltText} onChange={(event) => setGalleryAltText(event.target.value)} placeholder={`${product.name} alternate view`} maxLength={180} />
                <button type="submit" disabled={addingImage || !galleryPath.trim()}>{addingImage ? 'Adding image…' : 'Add to gallery'}</button>
              </form>
            </details>
          )}
        </div>

        <div className="detail-product-copy">
          <p className="eyebrow">{product.categoryName || 'VEYORA SELECT'}</p>
          <h1 id="product-detail-title">{product.name}</h1>
          <div className="detail-review-summary">
            <Stars value={reviewSummary.averageRating} />
            <strong>{Number(reviewSummary.averageRating || 0).toFixed(1)}</strong>
            <a href="#product-reviews">{reviewSummary.totalReviews} {reviewSummary.totalReviews === 1 ? 'review' : 'reviews'}</a>
          </div>
          <p className="detail-price">{money(product.price)}</p>
          <p className="detail-description">{product.description || 'A thoughtfully selected everyday essential, chosen to bring a little more ease to your routine.'}</p>

          <div className={`detail-stock ${product.stock > 0 ? 'available' : 'unavailable'}`}>
            <span className="detail-stock-dot" />{stockLabel}
          </div>
          <div className="detail-purchase-actions">
            {user?.role === 'CUSTOMER' && <button className="button button-primary detail-add-button" type="button" disabled={product.stock < 1 || adding} onClick={addToBag}>{adding ? 'Adding to bag…' : 'Add to bag'} <span aria-hidden="true">＋</span></button>}
            {user?.role === 'ADMIN' && <Link className="button button-primary detail-add-button" to="/admin">Manage product</Link>}
            <Link className="button button-outline detail-bag-link" to={user?.role === 'ADMIN' ? '/admin' : '/cart'}>{user?.role === 'ADMIN' ? 'Open studio' : 'View my bag'} ↗</Link>
          </div>

          <div className="detail-service-notes">
            <div><span>01</span><p><strong>Thoughtful essentials</strong><small>Considered for everyday use.</small></p></div>
            <div><span>02</span><p><strong>Secure checkout</strong><small>Protected payment experience.</small></p></div>
            <div><span>03</span><p><strong>Order updates</strong><small>Follow your purchase in your account.</small></p></div>
          </div>
        </div>
      </section>

      <section className="detail-description-panel">
        <div><p className="eyebrow">THE DETAILS</p><h2>Made for your everyday.</h2></div>
        <p>{product.description || `${product.name} is part of the Veyora ${product.categoryName} collection. A considered choice for daily routines, selected with practicality and simplicity in mind.`}</p>
        <div className="detail-facts"><span>Category <strong>{product.categoryName}</strong></span><span>Availability <strong>{product.stock > 0 ? 'In stock' : 'Out of stock'}</strong></span><span>Product code <strong>VY-{String(product.id).padStart(5, '0')}</strong></span></div>
      </section>

      <section className="detail-reviews-section" id="product-reviews">
        <div className="detail-reviews-heading">
          <div><p className="eyebrow">CUSTOMER NOTES</p><h2>Reviews & ratings</h2><p>Real feedback shared by Veyora customers.</p></div>
          <div className="detail-rating-card"><strong>{Number(reviewSummary.averageRating || 0).toFixed(1)}</strong><Stars value={reviewSummary.averageRating} large /><span>{reviewSummary.totalReviews} total {reviewSummary.totalReviews === 1 ? 'review' : 'reviews'}</span></div>
        </div>

        <div className="detail-reviews-grid">
          <div className="detail-review-list">
            {reviewSummary.reviews?.length ? reviewSummary.reviews.map((review) => (
              <article className="detail-review-card" key={review.id}>
                <div className="detail-review-card-top"><strong>{review.reviewerName}</strong><time>{dateLabel(review.createdAt)}</time></div>
                <Stars value={review.rating} />
                <p>{review.comment}</p>
              </article>
            )) : <div className="detail-no-reviews"><span>✳</span><h3>No reviews yet</h3><p>Be the first to share your experience with this product.</p></div>}
          </div>

          <aside className="detail-review-form-wrap">
            <p className="eyebrow">SHARE YOUR EXPERIENCE</p>
            <h3>Write a review</h3>
            {user?.role === 'CUSTOMER' && reviewSummary.canReview ? (
              <form className="detail-review-form" onSubmit={submitReview}>
                <label>Your rating</label>
                <div className="detail-rating-picker" role="radiogroup" aria-label="Choose a rating">
                  {[1, 2, 3, 4, 5].map((value) => <button type="button" key={value} onClick={() => setRating(value)} aria-pressed={rating === value} aria-label={`${value} star${value === 1 ? '' : 's'}`}>{value <= rating ? '★' : '☆'}</button>)}
                </div>
                <label htmlFor="product-review-comment">Your review</label>
                <textarea id="product-review-comment" value={comment} onChange={(event) => setComment(event.target.value)} placeholder="What did you think about this product?" minLength={5} maxLength={1000} rows={5} required />
                <small>{comment.length}/1000 characters</small>
                <button className="button button-primary" type="submit" disabled={submittingReview || comment.trim().length < 5}>{submittingReview ? 'Publishing…' : 'Publish review'}</button>
              </form>
            ) : user?.role === 'CUSTOMER' ? (
              <p className="detail-review-note">You have already reviewed this product. Thank you for sharing your feedback.</p>
            ) : <p className="detail-review-note">Sign in with a customer account to share a product review.</p>}
          </aside>
        </div>
      </section>

      {relatedProducts.length > 0 && (
        <section className="detail-related-section">
          <div className="detail-related-heading"><div><p className="eyebrow">CONTINUE EXPLORING</p><h2>More from {product.categoryName}</h2></div><Link to="/products">View all products ↗</Link></div>
          <div className="detail-related-grid">
            {relatedProducts.map((item) => <Link className="detail-related-card" to={`/products/${item.id}`} key={item.id}>
              <div>{item.imageUrl ? <img src={item.imageUrl} alt={item.name} loading="lazy" /> : <span>V</span>}</div>
              <small>{item.categoryName}</small><strong>{item.name}</strong><b>{money(item.price)}</b>
            </Link>)}
          </div>
        </section>
      )}
    </div>
  );
}
