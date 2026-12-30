# C++ Library Management System

A small terminal application with book registration, case-insensitive search, borrowing/returns, and file persistence. The application uses fictional sample records in tests.

```sh
g++ -std=c++17 -Wall -Wextra -pedantic main.cpp -o library-manager
./library-manager --test
./library-manager
```

On Windows with MinGW, run `g++ -std=c++17 main.cpp -o library-manager.exe`, then `.\library-manager.exe --test` and `.\library-manager.exe`.

Data is saved to `library-data.txt` on exit; optionally pass a different file path. The save first writes a temporary file and then renames it. Quoted fields allow spaces in titles and authors. Source files are separate from persisted local data.

Testing covers invalid input, duplicate IDs, borrowing/return rules, missing books and a file round trip. Menu input uses complete lines so an invalid number does not leave the input stream stuck in a repeated error loop. This is a local single-user application, not a multi-user lending platform.
