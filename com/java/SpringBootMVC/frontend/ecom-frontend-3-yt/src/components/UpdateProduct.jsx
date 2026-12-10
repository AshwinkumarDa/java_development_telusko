import { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import axios from "axios";

const UpdateProduct = () => {
  const { id } = useParams();
  const navigate = useNavigate();

  const [image, setImage] = useState(null);
  const [previewUrl, setPreviewUrl] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  const [updateProduct, setUpdateProduct] = useState({
    id: null,
    name: "",
    description: "",
    brand: "",
    price: "",
    category: "",
    releaseDate: "",
    available: false,
    stockQuantity: "",
  });

  const convertBlobToFile = (blobData, fileName = "product-image.jpg") => {
    return new File([blobData], fileName, {
      type: blobData.type || "image/jpeg",
    });
  };

  useEffect(() => {
    const fetchProduct = async () => {
      try {
        setLoading(true);
        const response = await axios.get(
          `http://localhost:8080/api/product/${id}`
        );
        const data = response.data;

        const formattedDate =
          typeof data.releaseDate === "string" && data.releaseDate.length >= 10
            ? data.releaseDate.slice(0, 10)
            : "";

        setUpdateProduct({
          id: data.id ?? Number(id),
          name: data.name ?? "",
          description: data.description ?? data.description ?? "",
          brand: data.brand ?? "",
          price: data.price ?? "",
          category: data.category ?? "",
          releaseDate: formattedDate,
          available: Boolean(data.available ?? data.available),
          stockQuantity: data.stockQuantity ?? "",
        });

        try {
          const responseImage = await axios.get(
            `http://localhost:8080/api/product/${id}/image`,
            { responseType: "blob" }
          );
          const imageFile = convertBlobToFile(
            responseImage.data,
            data.imageName || `product-${id}.jpg`
          );
          setImage(imageFile);
          setPreviewUrl(URL.createObjectURL(imageFile));
        } catch (imgError) {
          console.warn("No existing image fetched:", imgError);
        }
      } catch (error) {
        console.error("Error fetching product:", error);
        alert("Failed to load product details.");
      } finally {
        setLoading(false);
      }
    };

    if (id) {
      fetchProduct();
    }
  }, [id]);

  useEffect(() => {
    return () => {
      if (previewUrl) {
        URL.revokeObjectURL(previewUrl);
      }
    };
  }, [previewUrl]);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setUpdateProduct((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  const handleImageChange = (e) => {
    const selectedFile = e.target.files?.[0];
    if (!selectedFile) return;

    if (previewUrl) {
      URL.revokeObjectURL(previewUrl);
    }
    setImage(selectedFile);
    setPreviewUrl(URL.createObjectURL(selectedFile));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);

    try {
      const payload = {
        ...updateProduct,
        id: updateProduct.id ?? Number(id),
        price: updateProduct.price === "" ? 0 : Number(updateProduct.price),
        stockQuantity:
          updateProduct.stockQuantity === ""
            ? 0
            : Number(updateProduct.stockQuantity),
      };

      const formData = new FormData();
      if (image) {
        formData.append("imageFile", image);
      }
      formData.append(
        "product",
        new Blob([JSON.stringify(payload)], {
          type: "application/json",
        })
      );

      await axios.put(`http://localhost:8080/api/product/${id}`, formData, {
        headers: { "Content-Type": "multipart/form-data" },
      });

      alert("Product updated successfully!");
      navigate(`/product/${id}`);
    } catch (error) {
      console.error("Error updating product:", error);
      alert("Failed to update product.");
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="container my-5">
        <p>Loading product details...</p>
      </div>
    );
  }

 return (
    <div
      className="update-product-page"
      style={{
        width: "100%",
        maxWidth: "900px",
        margin: "70px auto 24px auto",
        padding: "16px",
      }}
    >
      <div
        className="card shadow-sm p-4"
        style={{ width: "100%", maxWidth: "100%" }}
      >
        <h2 className="mb-4">Update Product</h2>

        <form onSubmit={handleSubmit} style={{ width: "100%", maxWidth: "100%" }}>
          <div className="row g-3">
            <div className="col-md-6" style={{ minWidth: "240px" }}>
              <label className="form-label d-block" htmlFor="name">
                Name
              </label>
              <input
                id="name"
                type="text"
                className="form-control"
                style={{ width: "100%" }}
                name="name"
                value={updateProduct.name}
                onChange={handleChange}
                required
              />
            </div>

            <div className="col-md-6" style={{ minWidth: "240px" }}>
              <label className="form-label d-block" htmlFor="brand">
                Brand
              </label>
              <input
                id="brand"
                type="text"
                className="form-control"
                style={{ width: "100%" }}
                name="brand"
                value={updateProduct.brand}
                onChange={handleChange}
                required
              />
            </div>

            <div className="col-12" style={{ width: "100%" }}>
              <label className="form-label d-block" htmlFor="description">
                Description
              </label>
              <textarea
                id="description"
                className="form-control"
                style={{ width: "100%" }}
                name="description"
                rows="3"
                value={updateProduct.description}
                onChange={handleChange}
                required
              />
            </div>

            <div className="col-md-4" style={{ minWidth: "180px" }}>
              <label className="form-label d-block" htmlFor="price">
                Price
              </label>
              <input
                id="price"
                type="number"
                step="0.01"
                className="form-control"
                style={{ width: "100%" }}
                name="price"
                value={updateProduct.price}
                onChange={handleChange}
                required
              />
            </div>

            <div className="col-md-4" style={{ minWidth: "180px" }}>
              <label className="form-label d-block" htmlFor="category">
                Category
              </label>
              <input
                id="category"
                type="text"
                className="form-control"
                style={{ width: "100%" }}
                name="category"
                value={updateProduct.category}
                onChange={handleChange}
                required
              />
            </div>

            <div className="col-md-4" style={{ minWidth: "180px" }}>
              <label className="form-label d-block" htmlFor="stockQuantity">
                Stock Quantity
              </label>
              <input
                id="stockQuantity"
                type="number"
                className="form-control"
                style={{ width: "100%" }}
                name="stockQuantity"
                value={updateProduct.stockQuantity}
                onChange={handleChange}
                required
              />
            </div>

            <div className="col-md-6" style={{ minWidth: "240px" }}>
              <label className="form-label d-block" htmlFor="releaseDate">
                Release Date
              </label>
              <input
                id="releaseDate"
                type="date"
                className="form-control"
                style={{ width: "100%" }}
                name="releaseDate"
                value={updateProduct.releaseDate}
                onChange={handleChange}
              />
            </div>

            <div className="col-md-6" style={{ minWidth: "240px" }}>
              <label className="form-label d-block" htmlFor="imageFile">
                Product Image
              </label>
              <input
                id="imageFile"
                type="file"
                accept="image/*"
                className="form-control"
                style={{ width: "100%" }}
                onChange={handleImageChange}
              />
              {previewUrl && (
                <div className="mt-2">
                  <img
                    src={previewUrl}
                    alt={updateProduct.name || "Product preview"}
                    style={{
                      width: "120px",
                      height: "120px",
                      objectFit: "cover",
                      borderRadius: "6px",
                    }}
                  />
                </div>
              )}
            </div>

            <div className="col-12 mt-3" style={{ width: "100%" }}>
              <div className="form-check">
                <input
                  id="available"
                  type="checkbox"
                  className="form-check-input"
                  name="available"
                  checked={updateProduct.available}
                  onChange={handleChange}
                />
                <label className="form-check-label" htmlFor="available">
                  Product Available
                </label>
              </div>
            </div>

            <div className="col-12 mt-3 d-flex gap-2" style={{ width: "100%" }}>
              <button
                type="submit"
                className="btn btn-primary"
                disabled={submitting}
              >
                {submitting ? "Updating..." : "Update Product"}
              </button>
              <button
                type="button"
                className="btn btn-secondary"
                onClick={() => navigate(-1)}
              >
                Cancel
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
};

export default UpdateProduct;