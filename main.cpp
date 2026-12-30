#include <chrono>
#include <cctype>
#include <algorithm>
#include <cassert>
#include <fstream>
#include <iomanip>
#include <iostream>
#include <map>
#include <sstream>
#include <stdexcept>
#include <string>
#include <vector>
#include <filesystem>

struct Book { int id; std::string title, author; bool checkedOut=false; };
class Library {
    std::map<int,Book> books;
    Book& get(int id) { auto it=books.find(id); if(it==books.end())throw std::invalid_argument("Unknown book ID");return it->second; }
public:
    void add(int id,std::string title,std::string author) {
        if(id<=0||title.find_first_not_of(" \t")==std::string::npos||author.find_first_not_of(" \t")==std::string::npos)
            throw std::invalid_argument("Positive ID, title, and author required");
        if(!books.emplace(id,Book{id,title,author,false}).second)throw std::invalid_argument("Duplicate book ID");
    }
    void borrow(int id){Book& b=get(id);if(b.checkedOut)throw std::invalid_argument("Already checked out");b.checkedOut=true;}
    void returnBook(int id){Book& b=get(id);if(!b.checkedOut)throw std::invalid_argument("Not checked out");b.checkedOut=false;}
    bool isBorrowed(int id){return get(id).checkedOut;}
    std::vector<Book> search(const std::string& term) const {
        std::vector<Book> result;
        std::string key=lower(term);
        for(auto& [id,b]:books)if(lower(b.title).find(key)!=std::string::npos||lower(b.author).find(key)!=std::string::npos)result.push_back(b);
        return result;
    }
    static std::string lower(std::string value){
        std::transform(value.begin(),value.end(),value.begin(),[](unsigned char c){return static_cast<char>(std::tolower(c));});return value;
    }
    void save(const std::filesystem::path& path) const {
        auto temp=path;temp+=".tmp";
        {std::ofstream out(temp);if(!out)throw std::runtime_error("Cannot open library file");
        for(auto& [id,b]:books)out<<id<<' '<<std::quoted(b.title)<<' '<<std::quoted(b.author)<<' '<<b.checkedOut<<'\n';
        out.close();if(!out)throw std::runtime_error("Save failed");}
        std::filesystem::rename(temp,path);
    }
    void load(const std::filesystem::path& path) {
        if(!std::filesystem::exists(path))return;
        std::ifstream in(path);if(!in)throw std::runtime_error("Cannot read library file");
        Library candidate;std::string line;
        while(std::getline(in,line)){
            std::istringstream row(line);int id,borrowed;std::string title,author,extra;
            if(!(row>>id>>std::quoted(title)>>std::quoted(author)>>borrowed)||(borrowed!=0&&borrowed!=1)||(row>>extra))
                throw std::runtime_error("Invalid library record");
            candidate.add(id,title,author);if(borrowed)candidate.borrow(id);
        }
        if(in.bad())throw std::runtime_error("Read failed");
        books=std::move(candidate.books);
    }
};
int parseInt(const std::string& text){
    size_t pos=0;int value=std::stoi(text,&pos);
    if(pos!=text.size())throw std::invalid_argument("Enter a whole number");
    return value;
}
struct EndOfInput : std::exception {};
std::string prompt(const std::string& text){std::string value;std::cout<<text<<": ";if(!std::getline(std::cin,value))throw EndOfInput{};return value;}
void check(bool value,const std::string& name){if(!value)throw std::runtime_error("FAIL "+name);std::cout<<"PASS "<<name<<'\n';}
template<typename F>void reject(F f,const std::string& name){try{f();throw std::runtime_error("FAIL "+name);}catch(const std::invalid_argument&){std::cout<<"PASS "<<name<<'\n';}}
void tests(){
    Library l;l.add(1,"The Sample Book","Demo Author");l.add(2,"Database Design","Pat Example");
    check(l.search("sample").size()==1,"case-insensitive search");
    reject([&]{l.add(1,"Duplicate","Author");},"duplicate ID");
    reject([&]{l.add(0,"Invalid","Author");},"invalid ID");
    l.borrow(1);check(l.isBorrowed(1),"borrow");
    reject([&]{l.borrow(1);},"double borrow");
    reject([&]{l.returnBook(2);},"invalid return");
    l.returnBook(1);check(!l.isBorrowed(1),"return");
    reject([&]{l.borrow(9);},"missing book");reject([&]{parseInt("1abc");},"invalid menu input");
    const auto path=std::filesystem::temp_directory_path()/("portfolio-library-test-"+std::to_string(std::chrono::steady_clock::now().time_since_epoch().count())+".txt");
    l.borrow(2);l.save(path);Library restored;restored.load(path);
    check(restored.search("").size()==2&&restored.isBorrowed(2),"persistence round trip");
    std::filesystem::remove(path);
}
int main(int argc,char** argv){
    try{
        if(argc>1&&std::string(argv[1])=="--test"){tests();return 0;}
        std::filesystem::path path=argc>1?argv[1]:"library-data.txt";
        Library library;library.load(path);
        while(true){
            std::cout<<"\n1 Add | 2 Search/list | 3 Borrow | 4 Return | 0 Save and exit\n";
            try{
                std::string choice=prompt("Choice");if(choice=="0"){library.save(path);return 0;}
                if(choice=="1"){int id=parseInt(prompt("ID"));auto title=prompt("Title");auto author=prompt("Author");library.add(id,title,author);}
                else if(choice=="2"){for(const auto& b:library.search(prompt("Title or author (empty for all)")))std::cout<<b.id<<" | "<<b.title<<" | "<<b.author<<" | "<<(b.checkedOut?"Checked out":"Available")<<'\n';}
                else if(choice=="3")library.borrow(parseInt(prompt("ID")));
                else if(choice=="4")library.returnBook(parseInt(prompt("ID")));
                else std::cout<<"Invalid choice\n";
            }catch(const EndOfInput&){library.save(path);return 0;}
            catch(const std::invalid_argument& e){std::cout<<e.what()<<'\n';}
            catch(const std::out_of_range&){std::cout<<"Number out of range\n";}
            if(!std::cin){library.save(path);return 0;}
        }
    }catch(const std::exception& e){std::cerr<<e.what()<<'\n';return 1;}
}
