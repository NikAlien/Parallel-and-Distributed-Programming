package org.example.Tasks;

import org.example.Models.Matrix;


public class ColoumnTask implements Runnable{

    final int startRow, startColumn, positionsToFill;
    final Matrix matrix1, matrix2, result;

    public ColoumnTask(int startRow, int startColumn, int positionsToFill, Matrix matrix1, Matrix matrix2, Matrix result) {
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
        int noRows = result.getRows();

        while(countPositionsToFill > 0){

            result.setElemOnPos(currentRow, currentColumn, Utils.computeMatrixElement(matrix1, matrix2, currentRow, currentColumn));
            currentRow++;
            countPositionsToFill--;

            if(currentRow == noRows){
                currentRow = 0;
                currentColumn++;
            }
        }
    }

}
