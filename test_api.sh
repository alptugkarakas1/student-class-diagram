#!/bin/bash
# Calls every endpoint of the Student API, including error cases.
# Start the server first:  java -cp out com.university.StudentApi
B=http://localhost:8080
J="Content-Type: application/json"
run() { echo; echo ">>> curl $*"; curl -s -w "\n[HTTP %{http_code}]\n" "$@"; }

run -X GET    $B/students
run -X GET    $B/students/2021001
run -X POST   $B/students -H "$J" -d '{"studentId":"2021002","firstName":"Ayse","lastName":"Demir","email":"ayse.demir@uni.edu.tr","year":2,"city":"Nicosia","country":"Cyprus","department":"SWE"}'
run -X POST   $B/students -H "$J" -d '{"studentId":"2021003","firstName":"Can","lastName":"Kaya","email":"wrong-email"}'
run -X POST   $B/students -H "$J" -d '{"studentId":"2021001","firstName":"Copy","lastName":"Student","email":"copy@uni.edu.tr"}'
run -X PUT    $B/students/2021002 -H "$J" -d '{"email":"ayse.d@uni.edu.tr","department":"CMPE"}'
run -X POST   $B/students/2021002/enrollments -H "$J" -d '{"courseCode":"SWE304","semester":"2026-Fall"}'
run -X POST   $B/students/2021002/enrollments -H "$J" -d '{"courseCode":"SWE304","semester":"2026-Fall"}'
run -X POST   $B/students/2021002/enrollments -H "$J" -d '{"courseCode":"SWE499","semester":"2026-Fall"}'
run -X POST   $B/students/2021001/enrollments -H "$J" -d '{"courseCode":"SWE499","semester":"2026-Fall"}'
run -X PUT    $B/students/2021002/enrollments/SWE304 -H "$J" -d '{"semester":"2026-Fall","grade":"BB"}'
run -X DELETE "$B/students/2021002/enrollments/SWE499?semester=2026-Fall"
run -X GET    $B/courses
run -X GET    $B/departments
run -X DELETE $B/students/2021002
run -X GET    $B/students/2021002
run -X PATCH  $B/students
