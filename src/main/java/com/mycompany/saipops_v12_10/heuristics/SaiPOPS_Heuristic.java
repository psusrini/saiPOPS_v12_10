/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.saipops_v12_10.heuristics;
    
 
import static com.mycompany.saipops_v12_10.Constants.BILLION;
import static com.mycompany.saipops_v12_10.Constants.DOUBLE_ONE;
import static com.mycompany.saipops_v12_10.Constants.DOUBLE_ZERO;
import static com.mycompany.saipops_v12_10.Constants.TWO;
import com.mycompany.saipops_v12_10.constraints.*;
import com.mycompany.saipops_v12_10.utils.MathUtils;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 *
 * @author sst119
 *  
 * 
 *  
 */
public   class SaiPOPS_Heuristic  extends Sai_BASE_Heuristic{
    //
       
    public SaiPOPS_Heuristic (  Set<Attributes> attributes ,     
            TreeMap<String, Double>  objectiveFunctionMap  ){
         super ( attributes ,     objectiveFunctionMap);
    } 
    
    @Override
    protected TreeSet<String>  selectBranchingVariable  (){
        TreeSet<String>  winners = new  TreeSet<String> ();
   
        winners.addAll( getPrimaryOnlyVariables());
        
        if (winners.isEmpty()){
            winners.addAll(this.fractionalPrimaryVariablesWithFrequency_AtLowestDim.keySet() );
        }
        
        //highest obj magn
        winners = MathUtils.getMaxObjMagn(winners, objectiveFunctionMap );
        
        //tie break on highest frequency
        winners = MathUtils.getMaxObjMagn(winners, this.fractionalPrimaryVariablesWithFrequency_AtLowestDim )  ;  
        
        return winners;
    }    
   
}
