import streamlit as st
from jpype import startJVM, JPackage, shutdownJVM, isJVMStarted

# Start JVM and import Java backend
if not isJVMStarted():
    startJVM(classpath=['../backend_classes/*'])
LibraryBackend = JPackage('LibraryBackend').LibraryBackend
backend = LibraryBackend()

st.title("Library Management System")
menu = ["Books", "Members", "Issue/Return", "Logs", "Admin"]
choice = st.sidebar.selectbox("Menu", menu)

if choice == "Admin":
    st.header("Admin Login")
    username = st.text_input("Username")
    password = st.text_input("Password", type="password")
    if st.button("Login"):
        if backend.login(username, password):
            st.success("Login successful")
        else:
            st.error("Login failed")

if choice == "Books":
    st.header("Book Management")
    title = st.text_input("Title")
    author = st.text_input("Author")
    year = st.number_input("Year", min_value=1000, max_value=2100)
    publisher = st.text_input("Publisher")
    if st.button("Add Book"):
        backend.addBook(title, author, year, publisher)
        st.success("Book added!")
    query = st.text_input("Search Books")
    if st.button("Search"):
        results = backend.searchBooks(query)
        st.table(results)

if choice == "Members":
    st.header("Member Management")
    name = st.text_input("Name")
    email = st.text_input("Email")
    if st.button("Add Member"):
        backend.addMember(name, email)
        st.success("Member added!")
    query = st.text_input("Search Members")
    if st.button("Search"):
        results = backend.searchMembers(query)
        st.table(results)

if choice == "Issue/Return":
    st.header("Issue Book")
    book_id = st.number_input("Book ID", min_value=1)
    member_id = st.number_input("Member ID", min_value=1)
    days = st.number_input("Borrow Days", min_value=1)
    if st.button("Issue"):
        if backend.issueBook(int(book_id), int(member_id), int(days)):
            st.success("Book Issued")
        else:
            st.error("Book Not Available")
    st.header("Return Book")
    loan_id = st.number_input("Loan ID", min_value=1)
    finePerDay = st.number_input("Fine Per Day", min_value=1)
    if st.button("Return"):
        fine = backend.returnBook(int(loan_id), int(finePerDay))
        if fine >= 0:
            st.success(f"Book Returned. Fine = {fine}")
        else:
            st.error("Invalid Loan ID")

if choice == "Logs":
    st.header("Borrowing Logs")
    logs = backend.getBorrowings()
    st.table(logs)

if st.button("Shutdown JVM"):
    shutdownJVM()