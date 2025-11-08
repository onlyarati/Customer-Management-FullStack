function LogoutButton() {
  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("role");
    localStorage.removeItem("username");
    alert("You have been logged out!");
    window.location.href = "/login"; // redirect to login
  };

  return <button onClick={handleLogout}>Logout</button>;
}

export default LogoutButton;
