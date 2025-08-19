package org.example.Tasks;

import org.example.Models.Matrix;

public class Utils {
    public static  int computeMatrixElement(Matrix matrix1, Matrix matrix2, int row, int column){
        int result = 0;
        if(row < matrix1.getRows() && column < matrix2.getColumns()){
            int i = 0;
            while(i < matrix1.getColumns()){
                result = result + matrix1.getElemFromPos(row, i) * matrix2.getElemFromPos(i, column);
                i++;
            }
        } else {
            throw new IllegalArgumentException();
        }

        return result;
    }
}
