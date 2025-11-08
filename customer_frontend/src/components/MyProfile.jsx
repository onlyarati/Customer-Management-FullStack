import { useEffect, useState } from "react";
import api from "../api/axios";

function MyProfile() {
  const [profile, setProfile] = useState(null);

  useEffect(() => {
    api
      .get("/api/customers/me")
      .then((res) => setProfile(res.data))
      .catch((err) => {
        console.error("Error fetching profile:", err);
        alert(err.response?.data || "Failed to fetch profile");
      });
  }, []);

  if (!profile) return <p>Loading profile...</p>;

  return (
    <div>
      <h2>My Profile</h2>
      <p><strong>Name:</strong> {profile.name}</p>
      <p><strong>Email:</strong> {profile.email}</p>
      <p><strong>Phone:</strong> {profile.phone}</p>
    </div>
  );
}

export default MyProfile;
