import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";

const API = "http://localhost:8080/api/hotels";

const emptyHotel = {
  name: "",
  location: "",
  destination: "",
  rating: "",
  description: "",
  imageUrl: "",
  amenities: "",
  pricePerNight: "",
  availableRooms: "",
};

function AdminHotels() {
  const [hotels, setHotels] = useState([]);
  const [form, setForm] = useState(emptyHotel);
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState("");

  const loadHotels = async () => {
    try {
      setLoading(true);

      const response = await fetch(API);

      if (!response.ok) {
        throw new Error("Unable to load hotels");
      }

      const data = await response.json();
      setHotels(Array.isArray(data) ? data : []);
    } catch (error) {
      setMessage("Hotel service is not running or cannot be reached.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadHotels();
  }, []);

  const handleChange = (event) => {
    const { name, value } = event.target;

    setForm((current) => ({
      ...current,
      [name]: value,
    }));
  };

  const resetForm = () => {
    setForm(emptyHotel);
    setEditingId(null);
    setMessage("");
  };

  const handleSubmit = async (event) => {
    event.preventDefault();

    try {
      setSaving(true);
      setMessage("");

      const payload = {
        name: form.name,
        location: form.location,
        destination: form.destination,
        rating: form.rating === "" ? null : Number(form.rating),
        description: form.description,
        imageUrl: form.imageUrl,
        amenities: form.amenities,
        pricePerNight:
          form.pricePerNight === "" ? null : Number(form.pricePerNight),
        availableRooms:
          form.availableRooms === "" ? null : Number(form.availableRooms),
      };

      const response = await fetch(
        editingId ? `${API}/${editingId}` : API,
        {
          method: editingId ? "PUT" : "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify(payload),
        }
      );

      if (!response.ok) {
        throw new Error("Unable to save hotel");
      }

      setMessage(
        editingId
          ? "Hotel updated successfully."
          : "Hotel added successfully."
      );

      resetForm();
      await loadHotels();
    } catch (error) {
      setMessage("Unable to save hotel. Check the Hotel Service.");
    } finally {
      setSaving(false);
    }
  };

  const handleEdit = (hotel) => {
    setEditingId(hotel.hotelId);

    setForm({
      name: hotel.name ?? "",
      location: hotel.location ?? "",
      destination: hotel.destination ?? "",
      rating: hotel.rating ?? "",
      description: hotel.description ?? "",
      imageUrl: hotel.imageUrl ?? "",
      amenities: hotel.amenities ?? "",
      pricePerNight: hotel.pricePerNight ?? "",
      availableRooms: hotel.availableRooms ?? "",
    });

    window.scrollTo({
      top: 0,
      behavior: "smooth",
    });
  };

  const handleDelete = async (hotelId) => {
    const confirmed = window.confirm(
      "Are you sure you want to delete this hotel?"
    );

    if (!confirmed) {
      return;
    }

    try {
      const response = await fetch(`${API}/${hotelId}`, {
        method: "DELETE",
      });

      if (!response.ok) {
        throw new Error("Unable to delete hotel");
      }

      setMessage("Hotel deleted successfully.");
      await loadHotels();
    } catch (error) {
      setMessage("Unable to delete hotel.");
    }
  };

  return (
    <div className="admin-page">

      <div className="admin-page-header">

        <div>
          <p className="section-label">
            VOYAGECRAFT ADMINISTRATION
          </p>

          <h2>
            Hotel Management
          </h2>

          <p>
            Add, update and manage hotels available for travelers.
          </p>
        </div>

        <Link
          to="/admin"
          className="admin-back-button"
        >
          ← Dashboard
        </Link>

      </div>

      {message && (
        <div className="admin-message">
          {message}
        </div>
      )}

      <section className="admin-hotel-form-card">

        <div className="admin-card-heading">

          <div>
            <h3>
              {editingId ? "Edit Hotel" : "Add New Hotel"}
            </h3>

            <p>
              Manage hotel information, pricing and room availability.
            </p>
          </div>

          {editingId && (
            <button
              type="button"
              className="admin-secondary-button"
              onClick={resetForm}
            >
              Cancel Edit
            </button>
          )}

        </div>

        <form
          className="admin-hotel-form"
          onSubmit={handleSubmit}
        >

          <div className="admin-form-grid">

            <div className="admin-form-field">
              <label>Hotel Name</label>
              <input
                name="name"
                value={form.name}
                onChange={handleChange}
                placeholder="e.g. Marine Vista Mumbai"
                required
              />
            </div>

            <div className="admin-form-field">
              <label>Destination</label>
              <input
                name="destination"
                value={form.destination}
                onChange={handleChange}
                placeholder="e.g. Mumbai"
                required
              />
            </div>

            <div className="admin-form-field">
              <label>Location</label>
              <input
                name="location"
                value={form.location}
                onChange={handleChange}
                placeholder="e.g. Colaba, Mumbai"
                required
              />
            </div>

            <div className="admin-form-field">
              <label>Rating</label>
              <input
                name="rating"
                type="number"
                min="0"
                max="5"
                step="0.1"
                value={form.rating}
                onChange={handleChange}
                placeholder="4.5"
              />
            </div>

            <div className="admin-form-field">
              <label>Price Per Night (₹)</label>
              <input
                name="pricePerNight"
                type="number"
                min="0"
                value={form.pricePerNight}
                onChange={handleChange}
                placeholder="5200"
                required
              />
            </div>

            <div className="admin-form-field">
              <label>Available Rooms</label>
              <input
                name="availableRooms"
                type="number"
                min="0"
                value={form.availableRooms}
                onChange={handleChange}
                placeholder="20"
                required
              />
            </div>

            <div className="admin-form-field admin-form-full">
              <label>Image URL</label>
              <input
                name="imageUrl"
                value={form.imageUrl}
                onChange={handleChange}
                placeholder="https://..."
              />
            </div>

            <div className="admin-form-field admin-form-full">
              <label>Amenities</label>
              <input
                name="amenities"
                value={form.amenities}
                onChange={handleChange}
                placeholder="WiFi, Pool, Breakfast, Parking"
              />
            </div>

            <div className="admin-form-field admin-form-full">
              <label>Description</label>
              <textarea
                name="description"
                value={form.description}
                onChange={handleChange}
                placeholder="Describe the hotel..."
                rows="4"
              />
            </div>

          </div>

          <button
            type="submit"
            className="admin-primary-button"
            disabled={saving}
          >
            {saving
              ? "Saving..."
              : editingId
                ? "Update Hotel"
                : "Add Hotel"}
          </button>

        </form>

      </section>

      <section className="admin-section">

        <div className="admin-card-heading">

          <div>
            <h3>
              Hotels
            </h3>

            <p>
              {hotels.length} hotel{hotels.length === 1 ? "" : "s"} in the system.
            </p>
          </div>

        </div>

        {loading ? (
          <div className="admin-empty-state">
            Loading hotels...
          </div>
        ) : hotels.length === 0 ? (
          <div className="admin-empty-state">
            No hotels added yet. Use the form above to add your first hotel.
          </div>
        ) : (
          <div className="admin-hotel-grid">

            {hotels.map((hotel) => (

              <article
                className="admin-hotel-card"
                key={hotel.hotelId}
              >

                <div className="admin-hotel-image">

                  {hotel.imageUrl ? (
                    <img
                      src={hotel.imageUrl}
                      alt={hotel.name}
                    />
                  ) : (
                    <span>
                      HOTEL
                    </span>
                  )}

                </div>

                <div className="admin-hotel-content">

                  <div className="admin-hotel-top">

                    <div>
                      <span className="admin-hotel-destination">
                        {hotel.destination}
                      </span>

                      <h4>
                        {hotel.name}
                      </h4>
                    </div>

                    <span className="admin-hotel-rating">
                      ★ {hotel.rating ?? "N/A"}
                    </span>

                  </div>

                  <p className="admin-hotel-location">
                    {hotel.location}
                  </p>

                  <p className="admin-hotel-description">
                    {hotel.description || "No description added."}
                  </p>

                  <div className="admin-hotel-meta">

                    <strong>
                      ₹{Number(hotel.pricePerNight || 0).toLocaleString("en-IN")}
                      <small>/night</small>
                    </strong>

                    <span>
                      {hotel.availableRooms ?? 0} rooms available
                    </span>

                  </div>

                  {hotel.amenities && (
                    <div className="admin-hotel-amenities">
                      {hotel.amenities}
                    </div>
                  )}

                  <div className="admin-hotel-actions">

                    <button
                      type="button"
                      className="admin-edit-button"
                      onClick={() => handleEdit(hotel)}
                    >
                      Edit
                    </button>

                    <button
                      type="button"
                      className="admin-delete-button"
                      onClick={() => handleDelete(hotel.hotelId)}
                    >
                      Delete
                    </button>

                  </div>

                </div>

              </article>

            ))}

          </div>
        )}

      </section>

    </div>
  );
}

export default AdminHotels;
