BOOK CATALOG.PY
             Import json
Import os

Class Book:
    Def __init__(self, title, author, isbn, publisher, year, category):
        Self.title = title
        Self.author = author
        Self.isbn = isbn
        Self.publisher = publisher
        Self.year = year
        Self.category = category

    Def to_dict(self):
        Return {
            ‘title’: self.title,
            ‘author’: self.author,
            ‘isbn’: self.isbn,
            ‘publisher’: self.publisher,
            ‘year’: self.year,
            ‘category’: self.category
        }

    @classmethod
    Def from_dict(cls, data):
        Return cls(data[‘title’], data[‘author’], data[‘isbn’], data[‘publisher’], data[‘year’], data[‘category’])

Def load_books(filename=’books.json’):
    If os.path.exists(filename):
        With open(filename, ‘r’) as file:
            Data = json.load(file)
            Return [Book.from_dict(book_data) for book_data in data]
    Return []

Def save_books(books, filename=’books.json’):
    With open(filename, ‘w’) as file:
        Json.dump([book.to_dict() for book in books], file, indent=4)

Def add_book(catalog):
    Title = input(“Enter title: “)
    Author = input(“Enter author: “)
    Isbn = input(“Enter ISBN: “)
    Publisher = input(“Enter publisher: “)
    Year = input(“Enter year: “)
    Category = input(“Enter category: “)
    Book = Book(title, author, isbn, publisher, year, category)
    Catalog.append(book)
    Save_books(catalog)
    Print(“Book added successfully!”)

Def list_books(catalog):
    If not catalog:
        Print(“No books in catalog.”)
        Return
    For I, book in enumerate(catalog, 1):
        Print(f”{i}. Title: {book.title}, Author: {book.author}, ISBN: {book.isbn}, Publisher: {book.publisher}, Year: {book.year}, Category: {book.category}”)

Def search_book(catalog):
    Search_term = input(“Enter title or ISBN to search: “).lower()
    Results = [book for book in catalog if search_term in book.title.lower() or search_term in book.isbn.lower()]
    If results:
        Print(“Search results:”)
        For book in results:
            Print(f”Title: {book.title}, Author: {book.author}, ISBN: {book.isbn}”)
    Else:
        Print(“No books found.”)

Def update_book(catalog):
    Search_term = input(“Enter title or ISBN to update: “).lower()
    For book in catalog:
        If search_term in book.title.lower() or search_term in book.isbn.lower():
            Print(f”Found: {book.title}”)
            Book.title = input(f”New title (current: {book.title}): “) or book.title
            Book.author = input(f”New author (current: {book.author}): “) or book.author
            Book.isbn = input(f”New ISBN (current: {book.isbn}): “) or book.isbn
            Book.publisher = input(f”New publisher (current: {book.publisher}): “) or book.publisher
            Book.year = input(f”New year (current: {book.year}): “) or book.year
            Book.category = input(f”New category (current: {book.category}): “) or book.category
            Save_books(catalog)
            Print(“Book updated!”)
            Return
    Print(“Book not found.”)

Def delete_book(catalog):
    Search_term = input(“Enter title or ISBN to delete: “).lower()
    For I, book in enumerate(catalog):
        If search_term in book.title.lower() or search_term in book.isbn.lower():
            Confirm = input(f”Delete ‘{book.title}’? (y/n): “)
            If confirm.lower() == ‘y’:
                Del catalog[i]
                Save_books(catalog)
                Print(“Book deleted!”)
            Return
    Print(“Book not found.”)
Def main():
    Catalog = load_books()
    While True:
        Print(“\n--- Book Catalog Management System ---“)
        Print(“1. Add Book”)
        Print(“2. List All Books”)
        Print(“3. Search Book”)
        Print(“4. Update Book”)
        Print(“5. Delete Book”)
        Print(“6. Exit”)
        Choice = input(“Choose an option: “
        If choice == ‘1’:
            Add_book(catalog)
        Elif choice == ‘2’:
            List_books(catalog)
        Elif choice == ‘3’:
            Search_book(catalog)
        Elif choice == ‘4’:
            Update_book(catalog)
        Elif choice == ‘5’:
            Delete_book(catalog)
        Elif choice == ‘6’:
            Print(“Thank you for using the system!”)
            Break
        Else:
            Print(“Invalid choice. Try again.”)
If __name__ == “__main__”:
    Main()




             GUI.PY

Import json
Import os
Import tkinter as tk
From tkinter import ttk, messagebox, scrolledtext

Class Book:
    Def __init__(self, title, author, isbn, publisher, year, category):
        Self.title = title
        Self.author = author
        Self.isbn = isbn
        Self.publisher = publisher
        Self.year = year
        Self.category = category

    Def to_dict(self):
        Return {
            ‘title’: self.title,
            ‘author’: self.author,
            ‘isbn’: self.isbn,
            ‘publisher’: self.publisher,
            ‘year’: self.year,
            ‘category’: self.category
        }

    @classmethod
    Def from_dict(cls, data):
        Return cls(data[‘title’], data[‘author’], data[‘isbn’], data[‘publisher’], data[‘year’], data[‘category’])

Def load_books(filename=’books.json’):
    If os.path.exists(filename):
        With open(filename, ‘r’) as file:
            Data = json.load(file)
            Return [Book.from_dict(book_data) for book_data in data]
    Return []

Def save_books(books, filename=’books.json’):
    With open(filename, ‘w’) as file:
        Json.dump([book.to_dict() for book in books], file, indent=4)

Class BookCatalogGUI:
    Def __init__(self, root):
        Self.root = root
        Self.root.title(“Book Catalog Management System”)
        Self.root.geometry(“400x300”)
        Self.catalog = load_books()

        # Main buttons
        Btn_frame = tk.Frame(root)
        Btn_frame.pack(pady=20)

        Tk.Button(btn_frame, text=”Add Book”, command=self.add_book, width=15).pack(pady=5)
        Tk.Button(btn_frame, text=”List Books”, command=self.list_books, width=15).pack(pady=5)
        Tk.Button(btn_frame, text=”Search Book”, command=self.search_book, width=15).pack(pady=5)
        Tk.Button(btn_frame, text=”Update Book”, command=self.update_book, width=15).pack(pady=5)
        Tk.Button(btn_frame, text=”Delete Book”, command=self.delete_book, width=15).pack(pady=5)
        Tk.Button(btn_frame, text=”Exit”, command=root.quit, width=15).pack(pady=5)

    Def book_dialog(self, title_text, book=None):
        Dialog = tk.Toplevel(self.root)
        Dialog.title(title_text)
        Dialog.geometry(“300x300”)
        Dialog.transient(self.root)
        Dialog.grab_set()

        Fields = [‘title’, ‘author’, ‘isbn’, ‘publisher’, ‘year’, ‘category’]
        Entries = {}

        For I, field in enumerate(fields):
            Tk.Label(dialog, text=field.capitalize() + “:”).grid(row=I, column=0, sticky=’w’, padx=10, pady=5)
            Entry = tk.Entry(dialog, width=25)
            Entry.grid(row=I, column=1, padx=10, pady=5)
            Entries[field] = entry
            If book:
                Entry.insert(0, getattr(book, field))

        Def save():
            New_book = Book(
                Entries[‘title’].get(),
                Entries[‘author’].get(),
                Entries[‘isbn’].get(),
                Entries[‘publisher’].get(),
                Entries[‘year’].get(),
                Entries[‘category’].get()
            )
            If book:
                # Update existing
                Idx = self.catalog.index(book)
                Self.catalog[idx] = new_book
            Else:
                # Add new
                Self.catalog.append(new_book)
            Save_books(self.catalog)
            Messagebox.showinfo(“Success”, “Book saved!”)
            Dialog.destroy()

        Tk.Button(dialog, text=”Save”, command=save).grid(row=len(fields), column=0, columnspan=2, pady=20)

    Def add_book(self):
        Self.book_dialog(“Add New Book”)

    Def list_books(self):
        List_win = tk.Toplevel(self.root)
        List_win.title(“Book List”)
        List_win.geometry(“600x400”)

        Text_area = scrolledtext.ScrolledText(list_win, wrap=tk.WORD, width=70, height=20)
        Text_area.pack(padx=10, pady=10, fill=tk.BOTH, expand=True)

        If not self.catalog:
            Text_area.insert(tk.END, “No books in catalog.”)
        Else:
            For I, book in enumerate(self.catalog, 1):
                Text = f”{i}. Title: {book.title}\n   Author: {book.author}\n   ISBN: {book.isbn}\n   Publisher: {book.publisher}\n   Year: {book.year}\n   Category: {book.category}\n\n”
                Text_area.insert(tk.END, text)
        Text_area.config(state=tk.DISABLED)

    Def search_results_window(self, results, title):
        Win = tk.Toplevel(self.root)
        Win.title(title)
        Win.geometry(“500x300”)

        Text_area = scrolledtext.ScrolledText(win, wrap=tk.WORD, width=60, height=15)
        Text_area.pack(padx=10, pady=10, fill=tk.BOTH, expand=True)

        If not results:
            Text_area.insert(tk.END, “No books found.”)
        Else:
            For book in results:
                Text = f”Title: {book.title}\nAuthor: {book.author}\nISBN: {book.isbn}\nPublisher: {book.publisher}\nYear: {book.year}\nCategory: {book.category}\n\n”
                Text_area.insert(tk.END, text)
        Text_area.config(state=tk.DISABLED)

    Def search_book(self):
        Search_win = tk.Toplevel(self.root)
        Search_win.title(“Search Book”)
        Search_win.geometry(“300x150”)
        Search_win.transient(self.root)
        Search_win.grab_set()

        Tk.Label(search_win, text=”Enter title or ISBN:”).pack(pady=10)
        Entry = tk.Entry(search_win, width=30)
        Entry.pack(pady=5)

        Def perform_search():
            Term = entry.get().lower()
            Results = [book for book in self.catalog if term in book.title.lower() or term in book.isbn.lower()]
            Self.search_results_window(results, f”Search Results for ‘{term}’”)
            Search_win.destroy()

        Tk.Button(search_win, text=”Search”, command=perform_search).pack(pady=10)

    Def update_book(self):
        Self.search_book_select(“Update”, self.perform_update)

    Def delete_book(self):
        Self.search_book_select(“Delete”, self.perform_delete)

    Def search_book_select(self, action, callback):
        Search_win = tk.Toplevel(self.root)
        Search_win.title(f”{action} Book – Search First”)
        Search_win.geometry(“400x300”)
        Search_win.transient(self.root)
        Search_win.grab_set()

        Tk.Label(search_win, text=”Enter title or ISBN to find:”).pack(pady=10)
        Entry = tk.Entry(search_win, width=30)
        Entry.pack(pady=5)

        Listbox = tk.Listbox(search_win, height=8, width=50)
        Listbox.pack(pady=10)

        Def update_list():
            Listbox.delete(0, tk.END)
            Term = entry.get().lower()
            Results = [book for book in self.catalog if term in book.title.lower() or term in book.isbn.lower()]
            For book in results:
                Listbox.insert(tk.END, f”{book.title} by {book.author} (ISBN: {book.isbn})”)

        Entry.bind(‘<KeyRelease>’, lambda e: update_list())
        Update_list()  # Initial if term provided

        Def select_and_callback():
            Selection = listbox.curselection()
            If selection:
                Idx = listbox.nearest(selection[0])
                Book = [b for b in self.catalog if b.title.lower() in entry.get().lower() or b.isbn.lower() in entry.get().lower()][idx]
                Callback(book)
                Search_win.destroy()
            Else:
                Messagebox.showwarning(“Warning”, “Select a book first.”)

        Tk.Button(search_win, text=f”{action} Selected”, command=select_and_callback).pack(pady=10)

    Def perform_update(self, book):
        Self.book_dialog(“Update Book”, book)

    Def perform_delete(self, book):
        If messagebox.askyesno(“Confirm Delete”, f”Delete ‘{book.title}’?”):
            Self.catalog.remove(book)
            Save_books(self.catalog)
            Messagebox.showinfo(“Success”, “Book deleted!”)

If __name__ == “__main__”:
    Root = tk.Tk()
    App = BookCatalogGUI(root)
    Root.mainloop()