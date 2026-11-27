    package com.zerosum.game;

    import com.zerosum.exception.InvalidMoveException; // Lets this file use our custom exception.

    import java.util.ArrayList; // used in validColumns() returns arraylist
    import java.util.List; // used in validColumns() returns list 




    public class Board { 

        public static final int DEFAULT_ROWS = 4; // static : all boards share it 
        public static final int DEFAULT_COLS = 5;// static member belong to the class, no to one object 
        public static final int DEFAULT_WIN_LENGTH = 4; 

        // Right, down, down-right, down-left. 
        private static final int[][] DIRECTIONS = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        private final int rows; // size of the board 
        private final int cols;
        private final int winLength; // line length to win 
        private final Disc[][] cells; // The grid ie A 2D array of Disc 

        public Board(int rows, int cols, int winLength) {  // Constructor(Makes a board of any size)


            
            if (rows <= 0 || cols <= 0 || winLength <= 0 || winLength > Math.max(rows, cols)) {
                throw new IllegalArgumentException( // A size of 0 or less is wrong  
                        "Invalid board size: rows=" + rows + ", cols=" + cols + ", winLength=" + winLength);
                        // A win length longer than both sides is impossible
            }
            this.rows = rows;  //Get rows number that came into constructor.
            this.cols = cols; // copies parameter into the field (this = field , rows = parameter)
            this.winLength = winLength;
            this.cells = new Disc[rows][cols]; //Makes the 2D array. At first every slot is null.
            for (int r = 0; r < rows; r++) {   // 2D array(grid that holds the board's cells.)
                for (int c = 0; c < cols; c++) { // going through each column in above used row
                    cells[r][c] = Disc.EMPTY;
                }
            }
        }
         


        // put a disc in a column:
        
        public void drop(int column, Disc disc) throws InvalidMoveException { // throws:(handle this checked exception.)
            if (disc == Disc.EMPTY) {
                throw new IllegalArgumentException("Cannot drop an EMPTY disc");
            }
            if (column < 1 || column > cols) {
                throw new InvalidMoveException("Column " + column + " is out of range (1-" + cols + ")");
            }
            if (!isValid(column)) {
                throw new InvalidMoveException("Column " + column + " is full");
            }
            int col = column - 1; //Changes 1-based to 0-based.
            
            int row = rows - 1; // Starts at the bottom row.


            //GRAVITY// 
            while (cells[row][col] != Disc.EMPTY) { // Moves up until it finds an empty cell.
                row--;
            }
            cells[row][col] = disc; // Puts the disc in that cell.
        }

        // Reading the board

        public boolean isValid(int column) { // True if column exists and top cell is empty.
                                                // top empty , yes space below 
            return column >= 1 && column <= cols && cells[0][column - 1] == Disc.EMPTY;
        }

        public List<Integer> validColumns() { // Makes a new ArrayList<>()
            List<Integer> valid = new ArrayList<>();
            for (int column = 1; column <= cols; column++) { // add every valid column number (counting from1)
                if (isValid(column)) { // if this column can take a disc 
                    valid.add(column); // adding column number to the list 
                }
            }
            return valid; // Returns  finished list 
            
            // ->  A BOT USES THIS TO PICK A MOVE 
        }

        
        public boolean hasWon(Disc disc) {
            if (disc == Disc.EMPTY) {
                return false; // A line of empty cells is not a win.
            }
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    for (int[] direction : DIRECTIONS) { // 3 loops : for each cell try each of 4 directions 
                        
                        if (lineFrom(r, c, direction[0], direction[1], disc)) { // if any line of length = 4 found  
                            
                            return true;// return true (A big W )
                        }
                    }
                }
            }
            return false; // no line found 
        }

        private boolean lineFrom(int row, int col, int rowStep, int colStep, Disc disc) { // only Board uses it(check1 line)
            for (int i = 0; i < winLength; i++) {   
                int r = row + i * rowStep; // Walks step by step in one direction.
                int c = col + i * colStep; // Walks step by step in one direction.
                
                if (r < 0 || r >= rows || c < 0 || c >= cols || cells[r][c] != disc) {
                    return false; // Stops if we leave the grid or find a different disc 
                }
            }
            return true; // All winLength cells matched. That is a win.
        }

        public boolean isFull() {
            return validColumns().isEmpty(); // No valid column left = board full = draw.
        }

        public int getCols() { // Getter for the number of columns.
            return cols;
        }

        
        
        
        public String keyFor(Disc mover) { // Makes a text key for the position
            if (mover == Disc.EMPTY) {    // A learning bot uses it to remember positions.

                throw new IllegalArgumentException("Mover must be X or O"); // handling error 
            }
            StringBuilder key = new StringBuilder(); // A changeable string
            for (int r = 0; r < rows; r++) { 
                if (r > 0) {
                    key.append('|'); // one character per cell , | seperates all rows 
                }
                for (int c = 0; c < cols; c++) {
                    key.append(keyChar(cells[r][c], mover));
                }
            }
            return key.toString(); // Changes the builder into a normal String.
        }

        private char keyChar(Disc cell, Disc mover) { // Empty = ., mover's disc = M, the other disc = O. 
            if (cell == Disc.EMPTY) { // X-to-move and O-to-move positions
                return '.';// the character for an empty cell.
            }
            return cell == mover ? 'M' : 'O'; // M-> mover's disc , O -> opponent disc
        }
        
        
        
        public String render() {
            StringBuilder out = new StringBuilder();
            for (int column = 1; column <= cols; column++) { // going through the columns, counting from 1.
                out.append(' ').append(column);
            }
            out.append('\n');
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    out.append(' ').append(cells[r][c].getSymbol()); // asking the disc for its character
                }//adding it after a space.
                out.append('\n');
            }
            return out.toString(); // builder -> string 
        }
    }
