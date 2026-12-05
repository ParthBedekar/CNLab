package model;

public class Frame {
    public int sequenceNumber;
    public char data;
    public Frame(int sequenceNumber, char data){
        this.sequenceNumber=sequenceNumber;
        this.data=data;
    }
    public static Frame toFrame(String s) {
        int sq = Integer.parseInt(s.substring(1, s.indexOf(',')));
        char data = s.charAt(s.indexOf(',') + 1);
        return new Frame(sq, data);
    }
    @Override
    public String toString(){
        char sq = (char) (this.sequenceNumber + '0');
        StringBuilder sb=new StringBuilder();
        sb.append('{');
        sb.append(sq);
        sb.append(',');
        sb.append(data);
        sb.append('}');
        sb.append('\n');
        return sb.toString();
    }
}
