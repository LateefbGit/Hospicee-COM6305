"""Generates the Release 0 design diagrams (use-case, class, activity) as PNGs."""
import os
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch, Ellipse, Rectangle, Circle

OUT = os.path.dirname(os.path.abspath(__file__))


def canvas(title, w=14, h=9):
    fig, ax = plt.subplots(figsize=(w, h))
    ax.set_xlim(0, 100); ax.set_ylim(0, 100); ax.axis("off")
    ax.set_title(title, fontsize=15, fontweight="bold")
    return fig, ax


def arrow(ax, a, b, style="-|>", ls="-"):
    ax.annotate("", xy=b, xytext=a, arrowprops=dict(arrowstyle=style, lw=1.2, ls=ls, color="#333"))


# ---------- Use-case diagram ----------
fig, ax = canvas("Use-Case Diagram – Secure Hospice Management App")
ax.add_patch(Rectangle((28, 3), 54, 90, fill=False, lw=1.5))
ax.text(55, 95, "System boundary", ha="center", fontsize=10, style="italic")
cases = [
    ("Login / Logout", 88), ("Manage staff & accounts", 79), ("Register patient", 70),
    ("View / search patients", 61), ("Schedule appointment", 52), ("Record visit", 43),
    ("Create care record", 34), ("Record observations", 25), ("View audit log", 16),
]
pos = {}
for name, y in cases:
    ax.add_patch(Ellipse((55, y), 34, 7, fc="#e8f1fb", ec="#1f4e79"))
    ax.text(55, y, name, ha="center", va="center", fontsize=9)
    pos[name] = (38, y)
actors = {
    "Administrator": (10, 78, ["Login / Logout", "Manage staff & accounts", "View audit log"]),
    "Receptionist": (10, 57, ["Login / Logout", "Register patient", "View / search patients", "Schedule appointment"]),
    "Doctor": (90, 62, ["Login / Logout", "Schedule appointment", "Record visit", "Create care record", "Record observations"]),
    "Nurse": (90, 38, ["Login / Logout", "Record visit", "Create care record", "Record observations"]),
    "Healthcare Assistant": (90, 17, ["Login / Logout", "Record observations"]),
}
for name, (x, y, uc) in actors.items():
    ax.add_patch(Circle((x, y + 5), 1.6, fc="white", ec="black"))
    ax.plot([x, x], [y + 3.4, y - 1], "k"); ax.plot([x - 2.5, x + 2.5], [y + 1.5, y + 1.5], "k")
    ax.plot([x, x - 2], [y - 1, y - 5], "k"); ax.plot([x, x + 2], [y - 1, y - 5], "k")
    ax.text(x, y - 8, name, ha="center", fontsize=9, fontweight="bold")
    for u in uc:
        ux = 38 if x < 50 else 72
        uy = dict(cases)[u]
        ax.plot([x + (3 if x < 50 else -3), ux], [y, uy], color="#888", lw=0.8)
fig.savefig(os.path.join(OUT, "use-case-diagram.png"), dpi=130, bbox_inches="tight"); plt.close(fig)

# ---------- Class diagram ----------
fig, ax = canvas("Class Diagram – Core Domain and Security Classes", 15, 9)


def cls(x, y, w, name, attrs, color="#fff8e1"):
    h = 5 + 3.2 * len(attrs)
    ax.add_patch(Rectangle((x, y - h), w, h, fc=color, ec="black"))
    ax.add_patch(Rectangle((x, y - 5), w, 5, fc="#ffe082", ec="black"))
    ax.text(x + w / 2, y - 2.5, name, ha="center", va="center", fontweight="bold", fontsize=9)
    for i, a in enumerate(attrs):
        ax.text(x + 1, y - 7.6 - 3.2 * i, a, fontsize=7.5, va="center")
    return (x, y, w, h)


r = cls(2, 95, 20, "Role", ["id: Long", "name: RoleName"])
u = cls(30, 95, 26, "User", ["id: Long", "username: String", "passwordHash: String", "salt: String", "roleId: Long", "failedAttempts: Int", "lockedUntil: Long"])
s = cls(64, 95, 24, "Staff", ["id: Long", "userId: Long", "firstName, surname", "jobTitle", "email"])
p = cls(2, 60, 28, "Patient", ["id: Long", "patientNumber: String", "firstName, surname", "dateOfBirth, gender", "phone", "nextOfKin*", "admissionDate"])
a = cls(38, 60, 26, "Appointment (R2)", ["id", "patientId", "clinicianId", "start, end", "purpose", "status"])
v = cls(70, 60, 26, "Visit (R2)", ["id", "patientId", "staffId", "visitDate", "status"])
c = cls(2, 28, 30, "CareRecord (R3)", ["id", "patientId", "authorId", "type", "encryptedContent", "createdAt, updatedAt"])
sec = cls(42, 28, 26, "Rbac / Permission", ["can(role, permission)"], "#e3f2fd")
ses = cls(72, 28, 24, "SessionManager", ["session: Session?", "validate()", "end()"], "#e3f2fd")
for (A, B, lab) in [((22, 88), (30, 88), "1..*"), ((56, 88), (64, 88), "1..1")]:
    arrow(ax, A, B, "-")
    ax.text((A[0] + B[0]) / 2, A[1] + 1.5, lab, fontsize=7, ha="center")
arrow(ax, (16, 32.6), (16, 28), "-"); ax.text(17, 30, "1..*", fontsize=7)
arrow(ax, (30, 50), (38, 50), "-"); ax.text(31, 51.5, "1..*", fontsize=7)
arrow(ax, (64, 74), (56, 60), "-", "--"); ax.text(62, 67, "clinician", fontsize=7)
arrow(ax, (80, 74), (80, 60), "-", "--"); ax.text(81, 67, "staff", fontsize=7)
ax.text(2, 12, "Patient 1..* Visit (via patientId); Staff 1..* Appointment / Visit / CareRecord (authorId).\nRelease tags show when each class is introduced.", fontsize=8, style="italic")
fig.savefig(os.path.join(OUT, "class-diagram.png"), dpi=130, bbox_inches="tight"); plt.close(fig)

# ---------- Activity diagram (login + secure access) ----------
fig, ax = canvas("Activity Diagram – Login and Role-Based Access", 10, 12)
steps = [
    (90, "Start", "start"), (82, "Enter username and password", "act"),
    (73, "Validate input (length / format)", "act"), (64, "Account locked?", "dec"),
    (53, "Verify salted PBKDF2 hash", "act"), (44, "Valid?", "dec"),
    (34, "Start in-memory session (role)", "act"), (25, "Show role-specific dashboard", "act"),
    (16, "Each action: check permission", "act"), (7, "End (logout / idle timeout)", "end"),
]
for y, t, k in steps:
    if k == "start":
        ax.add_patch(Circle((50, y), 2, fc="black"))
    elif k == "end":
        ax.add_patch(FancyBboxPatch((32, y - 2.5), 36, 5, boxstyle="round,pad=0.3", fc="#ffcdd2", ec="black"))
        ax.text(50, y, t, ha="center", va="center", fontsize=9)
    elif k == "dec":
        ax.add_patch(plt.Polygon([[50, y + 4], [62, y], [50, y - 4], [38, y]], fc="#fff3cd", ec="black"))
        ax.text(50, y, t, ha="center", va="center", fontsize=8)
    else:
        ax.add_patch(FancyBboxPatch((32, y - 2.5), 36, 5, boxstyle="round,pad=0.3", fc="#e8f1fb", ec="#1f4e79"))
        ax.text(50, y, t, ha="center", va="center", fontsize=9)
ys = [s[0] for s in steps]
for i in range(len(ys) - 1):
    arrow(ax, (50, ys[i] - (2.8 if steps[i][2] != "dec" else 4)), (50, ys[i + 1] + (3 if steps[i + 1][2] != "dec" else 4)))
ax.text(52, 60.2, "no", fontsize=8); ax.text(52, 40.2, "yes", fontsize=8)
ax.text(66, 64, "yes → show 'locked' message", fontsize=8); arrow(ax, (62, 64), (65, 64))
ax.text(66, 44, "no → count failure, audit,\ngeneric error", fontsize=8); arrow(ax, (62, 44), (65, 44))
fig.savefig(os.path.join(OUT, "activity-diagram.png"), dpi=130, bbox_inches="tight"); plt.close(fig)
print("diagrams written to", OUT)
