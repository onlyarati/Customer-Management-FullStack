import { useEffect, useState } from "react";
import api from "../api/axios";

function CustomerList() {
  const [customers, setCustomers] = useState([]);

  const fetchCustomers = () => {
    api
      .get("/api/customers")
      .then((res) => setCustomers(res.data))
      .catch((err) => {
        console.error("Error fetching customers:", err);
        alert(err.response?.data || "Unauthorized or failed to fetch data");
      });
  };

  useEffect(() => {
    fetchCustomers();
  }, []);

  const handleDelete = async (id) => {
    if (!window.confirm("Are you sure you want to delete this customer?")) return;
    try {
      await api.delete(`/api/customers/${id}`);
      alert("Customer deleted successfully!");
      fetchCustomers();
    } catch (err) {
      console.error("Error deleting customer:", err);
      alert("Failed to delete customer");
    }
  };

  return (
    <div>
      <h2>All Customers (Admin Panel)</h2>
      <ul>
        {Array.isArray(customers) && customers.length > 0 ? (
          customers.map((c) => (
            <li key={c.id}>
              <strong>{c.name}</strong> — {c.email} — {c.phone}
              {"  "}
              <button onClick={() => handleDelete(c.id)}>Delete</button>
            </li>
          ))
        ) : (
          <li>No customers found</li>
        )}
      </ul>
    </div>
  );
}

export default CustomerList;
