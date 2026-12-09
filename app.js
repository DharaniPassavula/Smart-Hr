const API = "http://localhost:8080/api";

function showMessage(message, type = "success") {
  const box = document.getElementById("message");
  box.className = `alert alert-${type}`;
  box.textContent = message;
  window.scrollTo({ top: 0, behavior: "smooth" });
  setTimeout(() => box.classList.add("d-none"), 4000);
}
async function request(path, options = {}) {
  const response = await fetch(`${API}${path}`, {
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options
  });
  if (!response.ok) {
    let detail = `Request failed (${response.status})`;
    try { const body = await response.json(); detail = body.message || body.detail || detail; } catch {}
    throw new Error(detail);
  }
  if (response.status === 204) return null;
  return response.json();
}
const escapeHtml = value => String(value ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));

async function loadDashboard() {
  try {
    const d = await request("/dashboard");
    document.getElementById("totalEmployees").textContent = d.totalEmployees;
    document.getElementById("presentToday").textContent = d.presentToday;
    document.getElementById("pendingLeaves").textContent = d.pendingLeaves;
    document.getElementById("approvedLeaves").textContent = d.approvedLeaves;
  } catch (e) { showMessage(e.message, "danger"); }
}
async function loadEmployees() {
  try {
    const employees = await request("/employees");
    const body = document.getElementById("employeeRows");
    body.innerHTML = employees.length ? employees.map(e => `<tr>
      <td><strong>${escapeHtml(e.fullName)}</strong><div class="small text-secondary">ID: ${e.id}</div></td>
      <td>${escapeHtml(e.email)}</td><td>${escapeHtml(e.department)}</td>
      <td>${escapeHtml(e.designation)}</td>
      <td><button class="btn btn-sm btn-outline-danger" onclick="deleteEmployee(${e.id})">Delete</button></td>
    </tr>`).join("") : '<tr><td colspan="5">No employees yet.</td></tr>';
  } catch (e) { showMessage(e.message, "danger"); }
}
async function loadAttendance() {
  try {
    const rows = await request("/attendance");
    document.getElementById("attendanceRows").innerHTML = rows.map(a => `<tr>
      <td>${escapeHtml(a.employee.fullName)} (ID ${a.employee.id})</td><td>${a.workDate}</td>
      <td>${a.checkIn || "-"}</td><td>${a.checkOut || "-"}</td>
      <td>${a.checkOut ? "Completed" : `<button class="btn btn-sm btn-outline-primary" onclick="checkOut(${a.id})">Check out</button>`}</td>
    </tr>`).join("") || '<tr><td colspan="5">No attendance records.</td></tr>';
  } catch (e) { showMessage(e.message, "danger"); }
}
async function loadLeaves() {
  try {
    const rows = await request("/leaves");
    document.getElementById("leaveRows").innerHTML = rows.map(l => `<tr>
      <td>${escapeHtml(l.employee.fullName)} (ID ${l.employee.id})</td>
      <td>${l.startDate} to ${l.endDate}</td><td>${escapeHtml(l.reason)}</td>
      <td><span class="badge text-bg-${l.status === "APPROVED" ? "success" : l.status === "REJECTED" ? "danger" : "warning"}">${l.status}</span></td>
      <td>${l.status === "PENDING" ? `<button class="btn btn-sm btn-success me-1" onclick="decideLeave(${l.id},'APPROVED')">Approve</button><button class="btn btn-sm btn-outline-danger" onclick="decideLeave(${l.id},'REJECTED')">Reject</button>` : "-"}</td>
    </tr>`).join("") || '<tr><td colspan="5">No leave requests.</td></tr>';
  } catch (e) { showMessage(e.message, "danger"); }
}
async function refreshAll() { await Promise.all([loadDashboard(), loadEmployees(), loadAttendance(), loadLeaves()]); }

document.getElementById("employeeForm").addEventListener("submit", async event => {
  event.preventDefault();
  const payload = {
    fullName: fullName.value.trim(), email: email.value.trim(),
    department: department.value.trim(), designation: designation.value.trim(),
    phone: phone.value.trim(), joiningDate: joiningDate.value || null, status: "ACTIVE"
  };
  try {
    await request("/employees", { method: "POST", body: JSON.stringify(payload) });
    bootstrap.Modal.getInstance(document.getElementById("employeeModal")).hide();
    event.target.reset(); showMessage("Employee added successfully."); refreshAll();
  } catch (e) { showMessage(e.message, "danger"); }
});
document.getElementById("checkInBtn").addEventListener("click", async () => {
  const id = document.getElementById("attendanceEmployeeId").value;
  if (!id) return showMessage("Enter an employee ID.", "warning");
  try { await request(`/attendance/check-in/${id}`, { method: "POST" }); showMessage("Check-in recorded."); refreshAll(); }
  catch (e) { showMessage(e.message, "danger"); }
});
document.getElementById("leaveForm").addEventListener("submit", async event => {
  event.preventDefault();
  const payload = {
    employee: { id: Number(leaveEmployeeId.value) },
    startDate: leaveStart.value, endDate: leaveEnd.value, reason: leaveReason.value.trim()
  };
  try { await request("/leaves", { method: "POST", body: JSON.stringify(payload) }); event.target.reset(); showMessage("Leave request submitted."); refreshAll(); }
  catch (e) { showMessage(e.message, "danger"); }
});
async function deleteEmployee(id) {
  if (!confirm("Delete this employee?")) return;
  try { await request(`/employees/${id}`, { method: "DELETE" }); showMessage("Employee deleted."); refreshAll(); }
  catch (e) { showMessage(e.message, "danger"); }
}
async function checkOut(id) {
  try { await request(`/attendance/check-out/${id}`, { method: "PUT" }); showMessage("Check-out recorded."); refreshAll(); }
  catch (e) { showMessage(e.message, "danger"); }
}
async function decideLeave(id, status) {
  try { await request(`/leaves/${id}/decision?status=${status}`, { method: "PUT" }); showMessage(`Leave ${status.toLowerCase()}.`); refreshAll(); }
  catch (e) { showMessage(e.message, "danger"); }
}
window.deleteEmployee = deleteEmployee;
window.checkOut = checkOut;
window.decideLeave = decideLeave;
refreshAll();
