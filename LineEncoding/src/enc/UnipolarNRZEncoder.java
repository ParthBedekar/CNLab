package enc;

import model.Line;

import java.util.List;

public class UnipolarNRZEncoder implements Encoder{
    @Override
    public void encode(String bits, List<Line> lines) {
        int startX=10;
        int width=100;

        int height=100;
        int diff=70;
        char first=bits.charAt(0);

        lines.add(new Line(10,10,10,150));
        lines.add(new Line(10,1920,100,100));
        if(first=='0'){
            lines.add(new Line(startX,startX+width,height,height));
        }else{
            lines.add(new Line(startX,startX+width,height-diff,height-diff));
        }
        startX+=width;
        for(int i=1;i<bits.length();i++){
            char prev=bits.charAt(i-1);
            char curr=bits.charAt(i);
            if(curr=='0'){
                if(prev==curr){
                    lines.add(new Line(startX,startX+width,height,height));
                }else{
                    lines.add(new Line(startX,startX,height,height-diff));
                    lines.add(new Line(startX,startX+width,height,height));

                }
                startX+=width;
            }else if(curr=='1'){
                if(prev==curr){
                    lines.add(new Line(startX,startX+width,height-diff,height-diff));
                }else{
                    lines.add(new Line(startX,startX,height-diff,height));
                    lines.add(new Line(startX,startX+width,height-diff,height-diff));

                }
                startX+=width;
            }
        }
    }
}
