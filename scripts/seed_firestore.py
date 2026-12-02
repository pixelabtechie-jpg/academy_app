#!/usr/bin/env python3
"""
Firestore Seed Script for Academy Manager (ArenaFlow Clone).

Seeds:
  - 1 Academy (default_academy)
  - 3 Coaches
  - 5 Batches
  - 15 Students
  - 30 Days of Attendance Sessions
  - 20 Notifications
  - 15 Fee Invoices (1 per student, for Dashboard & Fees UI)

Usage:
  pip install firebase-admin
  python scripts/seed_firestore.py --service-account path/to/serviceAccountKey.json
  # or set GOOGLE_APPLICATION_CREDENTIALS=path/to/serviceAccountKey.json
  python scripts/seed_firestore.py
"""

from __future__ import annotations

import argparse
import os
import random
import sys
from datetime import datetime, timedelta, timezone

import firebase_admin
from firebase_admin import credentials, firestore


DEFAULT_ACADEMY_ID = "default_academy"


def init_firestore(service_account_path: str | None) -> firestore.Client:
    """Initialize Firebase Admin SDK and return a Firestore client."""
    if not firebase_admin._apps:
        if service_account_path:
            if not os.path.isfile(service_account_path):
                print(
                    f"Error: Service account file not found: {service_account_path}",
                    file=sys.stderr,
                )
                sys.exit(1)
            cred = credentials.Certificate(service_account_path)
            firebase_admin.initialize_app(cred)
        elif os.environ.get("GOOGLE_APPLICATION_CREDENTIALS"):
            firebase_admin.initialize_app()
        else:
            print(
                "Error: Provide --service-account <path> or set GOOGLE_APPLICATION_CREDENTIALS.",
                file=sys.stderr,
            )
            sys.exit(1)
    return firestore.client()


def clear_subcollections(academy_ref: firestore.DocumentReference) -> None:
    """Delete existing documents in seeded subcollections for a clean re-seed."""
    subcollections = ["coaches", "batches", "students", "attendance", "notifications", "fees"]
    for sub in subcollections:
        docs = list(academy_ref.collection(sub).stream())
        if not docs:
            continue
        batch = academy_ref._client.batch()
        for idx, doc in enumerate(docs, start=1):
            batch.delete(doc.reference)
            if idx % 400 == 0:
                batch.commit()
                batch = academy_ref._client.batch()
        batch.commit()
        print(f"Cleared {len(docs)} existing docs from '{sub}'.")


def seed_academy(db: firestore.Client, academy_id: str, now: datetime) -> firestore.DocumentReference:
    """Seed 1 academy document."""
    academy_ref = db.collection("academies").document(academy_id)
    academy_ref.set(
        {
            "id": academy_id,
            "name": "Academy Manager Pro",
            "logoUrl": "",
            "sports": ["CRICKET", "FOOTBALL", "BADMINTON", "TENNIS", "BASKETBALL"],
            "createdAt": now - timedelta(days=180),
        }
    )
    print(f"Seeded 1 academy: {academy_id}")
    return academy_ref


def seed_coaches(academy_ref: firestore.DocumentReference, academy_id: str) -> list[dict]:
    """Seed 3 coaches."""
    coaches = [
        {
            "id": "coach_1",
            "academyId": academy_id,
            "name": "Vikram Rathore",
            "phone": "+919876500101",
            "batchIds": ["batch_1", "batch_2"],
            "salary": 45000.0,
        },
        {
            "id": "coach_2",
            "academyId": academy_id,
            "name": "Ananya Deshmukh",
            "phone": "+919876500102",
            "batchIds": ["batch_3", "batch_4"],
            "salary": 42000.0,
        },
        {
            "id": "coach_3",
            "academyId": academy_id,
            "name": "Rohan Kulkarni",
            "phone": "+919876500103",
            "batchIds": ["batch_5"],
            "salary": 38000.0,
        },
    ]

    for coach in coaches:
        doc_id = coach["id"]
        payload = {k: v for k, v in coach.items() if k != "id"}
        academy_ref.collection("coaches").document(doc_id).set(payload)

    print(f"Seeded {len(coaches)} coaches.")
    return coaches


def seed_batches(academy_ref: firestore.DocumentReference, academy_id: str) -> list[dict]:
    """Seed 5 batches."""
    batches = [
        {
            "id": "batch_1",
            "academyId": academy_id,
            "name": "Morning Cricket U-14",
            "sport": "CRICKET",
            "coachId": "coach_1",
            "courtId": "Ground A",
            "schedule": {
                "days": ["MONDAY", "WEDNESDAY", "FRIDAY", "SATURDAY"],
                "startTime": "06:30",
                "endTime": "08:00",
            },
            "capacity": 20,
            "feeAmount": 2500.0,
        },
        {
            "id": "batch_2",
            "academyId": academy_id,
            "name": "Evening Football U-16",
            "sport": "FOOTBALL",
            "coachId": "coach_1",
            "courtId": "Turf 1",
            "schedule": {
                "days": ["TUESDAY", "THURSDAY", "SATURDAY"],
                "startTime": "17:00",
                "endTime": "18:30",
            },
            "capacity": 24,
            "feeAmount": 2200.0,
        },
        {
            "id": "batch_3",
            "academyId": academy_id,
            "name": "Badminton Intermediate",
            "sport": "BADMINTON",
            "coachId": "coach_2",
            "courtId": "Court 2",
            "schedule": {
                "days": ["MONDAY", "WEDNESDAY", "FRIDAY"],
                "startTime": "16:30",
                "endTime": "18:00",
            },
            "capacity": 12,
            "feeAmount": 3000.0,
        },
        {
            "id": "batch_4",
            "academyId": academy_id,
            "name": "Tennis Junior Pro",
            "sport": "TENNIS",
            "coachId": "coach_2",
            "courtId": "Clay Court 1",
            "schedule": {
                "days": ["TUESDAY", "THURSDAY", "SUNDAY"],
                "startTime": "07:00",
                "endTime": "08:30",
            },
            "capacity": 10,
            "feeAmount": 3500.0,
        },
        {
            "id": "batch_5",
            "academyId": academy_id,
            "name": "Basketball Fundamentals",
            "sport": "BASKETBALL",
            "coachId": "coach_3",
            "courtId": "Arena Court",
            "schedule": {
                "days": ["MONDAY", "TUESDAY", "THURSDAY", "SATURDAY"],
                "startTime": "18:00",
                "endTime": "19:30",
            },
            "capacity": 18,
            "feeAmount": 2400.0,
        },
    ]

    for batch_item in batches:
        doc_id = batch_item["id"]
        payload = {k: v for k, v in batch_item.items() if k != "id"}
        academy_ref.collection("batches").document(doc_id).set(payload)

    print(f"Seeded {len(batches)} batches.")
    return batches


def seed_students(
    academy_ref: firestore.DocumentReference, academy_id: str, now: datetime
) -> list[dict]:
    """Seed 15 students distributed across the 5 batches."""
    student_specs = [
        ("Aarav Sharma", "+919811001001", "2012-04-12", ["batch_1"], "+919811009001"),
        ("Vivaan Verma", "+919811001002", "2011-08-23", ["batch_1", "batch_2"], "+919811009002"),
        ("Aditya Nair", "+919811001003", "2012-11-05", ["batch_1"], "+919811009003"),
        ("Kabir Mehta", "+919811001004", "2010-02-18", ["batch_2"], "+919811009004"),
        ("Ishaan Patel", "+919811001005", "2010-09-30", ["batch_2"], "+919811009005"),
        ("Reyansh Gupta", "+919811001006", "2011-01-14", ["batch_2", "batch_5"], "+919811009006"),
        ("Diya Joshi", "+919811001007", "2012-06-21", ["batch_3"], "+919811009007"),
        ("Saanvi Iyer", "+919811001008", "2013-03-11", ["batch_3"], "+919811009008"),
        ("Anika Reddy", "+919811001009", "2011-12-02", ["batch_3", "batch_4"], "+919811009009"),
        ("Myra Kapoor", "+919811001010", "2012-07-19", ["batch_4"], "+919811009010"),
        ("Arjun Malhotra", "+919811001011", "2010-05-27", ["batch_4"], "+919811009011"),
        ("Devansh Rao", "+919811001012", "2011-10-08", ["batch_4"], "+919811009012"),
        ("Riya Chatterjee", "+919811001013", "2012-01-29", ["batch_5"], "+919811009013"),
        ("Kian Bose", "+919811001014", "2011-03-15", ["batch_5"], "+919811009014"),
        ("Tara Menon", "+919811001015", "2012-09-04", ["batch_1", "batch_5"], "+919811009015"),
    ]

    students = []
    for idx, (name, phone, dob, batch_ids, emergency) in enumerate(student_specs, start=1):
        student_id = f"student_{idx}"
        record = {
            "id": student_id,
            "academyId": academy_id,
            "name": name,
            "phone": phone,
            "dob": dob,
            "photoUrl": "",
            "batchIds": batch_ids,
            "emergencyContact": emergency,
            "joinDate": now - timedelta(days=90 - idx * 3),
        }
        payload = {k: v for k, v in record.items() if k != "id"}
        academy_ref.collection("students").document(student_id).set(payload)
        students.append(record)

    print(f"Seeded {len(students)} students.")
    return students


def seed_attendance(
    academy_ref: firestore.DocumentReference,
    batches: list[dict],
    students: list[dict],
    now: datetime,
) -> int:
    """Seed 30 days of attendance sessions across batches."""
    rng = random.Random(42)
    statuses = ["PRESENT", "PRESENT", "PRESENT", "PRESENT", "LATE", "ABSENT"]

    # Map each batch to its enrolled students
    batch_students: dict[str, list[str]] = {b["id"]: [] for b in batches}
    for s in students:
        for b_id in s["batchIds"]:
            if b_id in batch_students:
                batch_students[b_id].append(s["id"])

    session_count = 0
    batch_writer = academy_ref._client.batch()

    # Create 1 session per day for the last 30 days (rotating across the 5 batches)
    for day_offset in range(30):
        session_date = (now - timedelta(days=day_offset)).replace(
            hour=8, minute=0, second=0, microsecond=0
        )
        batch_obj = batches[day_offset % len(batches)]
        batch_id = batch_obj["id"]
        enrolled = batch_students.get(batch_id, [])

        records = [
            {"studentId": sid, "status": rng.choice(statuses)} for sid in enrolled
        ]

        session_id = f"att_day_{day_offset + 1:02d}_{batch_id}"
        doc_ref = academy_ref.collection("attendance").document(session_id)
        batch_writer.set(
            doc_ref,
            {
                "batchId": batch_id,
                "date": session_date,
                "records": records,
            },
        )
        session_count += 1

    batch_writer.commit()
    print(f"Seeded {session_count} attendance sessions (covering 30 days).")
    return session_count


def seed_notifications(
    academy_ref: firestore.DocumentReference, academy_id: str, now: datetime
) -> int:
    """Seed 20 notifications."""
    notifications = [
        ("Welcome to Academy Manager", "Your academy workspace is ready for the new season.", "ALL"),
        ("Monthly Fee Reminder", "Tuition fees for the current month are due by the 5th.", "PARENT"),
        ("Coach Briefing Scheduled", "All coaches meet at 5:30 PM on Friday in the main office.", "COACH"),
        ("Morning Cricket Practice", "Bring full kit and hydration bottles for Ground A drills.", "PARENT"),
        ("Turf 1 Maintenance Notice", "Evening Football U-16 will use Turf 2 this Thursday.", "ALL"),
        ("Inter-Academy Friendly Match", "U-14 Cricket squad selected for Saturday's friendly.", "PARENT"),
        ("Attendance Target Update", "Maintain 85%+ monthly attendance for tournament eligibility.", "ALL"),
        ("Badminton Shuttle Stock", "New feather shuttlecocks have been issued to Court 2.", "COACH"),
        ("Tennis Fitness Assessment", "Sprint and agility tests scheduled for Sunday morning.", "PARENT"),
        ("Basketball Scrimmage", "Full-court 5v5 practice game this Saturday at 6:00 PM.", "ALL"),
        ("Owner Monthly Summary", "Revenue collection reached 88% for the current billing cycle.", "OWNER"),
        ("Rain Contingency Plan", "Indoor warm-up drills will replace outdoor sessions if it rains.", "ALL"),
        ("Parent-Coach Meet", "Quarterly progress reviews open for booking next weekend.", "PARENT"),
        ("First Aid Kit Inspection", "Coaches please verify court-side medical kits before 4 PM.", "COACH"),
        ("New Student Orientation", "Welcome 3 new athletes joining our Basketball & Cricket batches.", "ALL"),
        ("Holiday Schedule Notice", "Academy remains open on Saturday; Sunday morning slots unchanged.", "ALL"),
        ("Fee Receipt Automation", "Digital receipts are now available in the Fees tab after payment.", "PARENT"),
        ("Equipment Inventory Audit", "Submit rackets, cones, and bib counts by Wednesday evening.", "COACH"),
        ("Overdue Invoice Alert", "2 student invoices are past due; follow up with parents.", "OWNER"),
        ("Championship Registration Open", "District Junior Open registrations close next Friday.", "ALL"),
    ]

    batch_writer = academy_ref._client.batch()
    for idx, (title, body, target_role) in enumerate(notifications, start=1):
        notif_id = f"notif_{idx:02d}"
        doc_ref = academy_ref.collection("notifications").document(notif_id)
        batch_writer.set(
            doc_ref,
            {
                "title": title,
                "body": body,
                "timestamp": now - timedelta(hours=idx * 6),
                "targetRole": target_role,
                "academyId": academy_id,
            },
        )
    batch_writer.commit()
    print(f"Seeded {len(notifications)} notifications.")
    return len(notifications)


def seed_fee_invoices(
    academy_ref: firestore.DocumentReference,
    academy_id: str,
    batches: list[dict],
    students: list[dict],
    now: datetime,
) -> int:
    """Seed 15 fee invoices (1 per student) so Fees & Dashboard screens are populated."""
    batch_fee_map = {b["id"]: b["feeAmount"] for b in batches}
    statuses = ["PAID", "PAID", "PENDING", "OVERDUE"]

    batch_writer = academy_ref._client.batch()
    for idx, student in enumerate(students, start=1):
        primary_batch = student["batchIds"][0]
        amount = float(batch_fee_map.get(primary_batch, 2500.0))
        status = statuses[idx % len(statuses)]
        due_date = now - timedelta(days=5) if status == "OVERDUE" else now + timedelta(days=7)

        payload: dict = {
            "academyId": academy_id,
            "studentId": student["id"],
            "amount": amount,
            "dueDate": due_date,
            "status": status,
        }
        if status == "PAID":
            payload["paidAt"] = now - timedelta(days=2)

        doc_ref = academy_ref.collection("fees").document(f"fee_{idx:02d}")
        batch_writer.set(doc_ref, payload)

    batch_writer.commit()
    print(f"Seeded {len(students)} fee invoices.")
    return len(students)


def main() -> None:
    parser = argparse.ArgumentParser(
        description="Seed Firestore with sample data for Academy Manager."
    )
    parser.add_argument(
        "--service-account",
        default=None,
        help="Path to Firebase service account JSON key file.",
    )
    parser.add_argument(
        "--academy-id",
        default=DEFAULT_ACADEMY_ID,
        help=f"Target academy document ID (default: {DEFAULT_ACADEMY_ID}).",
    )
    parser.add_argument(
        "--reset",
        action="store_true",
        help="Clear existing subcollection documents before seeding.",
    )
    args = parser.parse_args()

    db = init_firestore(args.service_account)
    now = datetime.now(timezone.utc)

    academy_ref = seed_academy(db, args.academy_id, now)
    if args.reset:
        clear_subcollections(academy_ref)

    seed_coaches(academy_ref, args.academy_id)
    batches = seed_batches(academy_ref, args.academy_id)
    students = seed_students(academy_ref, args.academy_id, now)
    seed_attendance(academy_ref, batches, students, now)
    seed_notifications(academy_ref, args.academy_id, now)
    seed_fee_invoices(academy_ref, args.academy_id, batches, students, now)

    print("Firestore seeding complete.")


if __name__ == "__main__":
    main()
