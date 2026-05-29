import sys
    
def main():
    filename = sys.argv[1]
    with open(filename, "r") as read_file:
        filename = filename.replace(".txt", "")
        with open(filename + "_output.txt", "w") as write_file:
            for line in read_file:
                write_file.write(line)
        
main()