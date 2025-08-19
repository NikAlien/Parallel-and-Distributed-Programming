package org.example.Tasks;

import org.example.Models.Matrix;

public class RowTask implements Runnable {
    final int startRow, startColumn, positionsToFill;
    final Matrix matrix1, matrix2, result;

    public RowTask(int startRow, int startColumn, int positionsToFill, Matrix matrix1, Matrix matrix2, Matrix result) {
        this.startRow = startRow;
        this.startColumn = startColumn;
        this.positionsToFill = positionsToFill;
        this.matrix1 = matrix1;
        this.matrix2 = matrix2;
        this.result = result;
    }

    @Override
     public void run() {
        int currentRow = startRow;
        int currentColumn = startColumn;
        int countPositionsToFill = positionsToFill;
        int noCols = result.getColumns();

        while(countPositionsToFill > 0){

            result.setElemOnPos(currentRow, currentColumn, Utils.computeMatrixElement(matrix1, matrix2, currentRow, currentColumn));

            currentColumn++;
            countPositionsToFill--;

            if(currentColumn == noCols){
                currentColumn = 0;
                currentRow++;
            }
        }
    }
}
